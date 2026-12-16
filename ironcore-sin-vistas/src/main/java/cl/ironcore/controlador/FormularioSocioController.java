package cl.ironcore.controlador;

import cl.ironcore.excepciones.AccesoDatosException;
import cl.ironcore.excepciones.SocioDuplicadoException;
import cl.ironcore.modelo.Plan;
import cl.ironcore.modelo.Socio;
import cl.ironcore.util.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de la vista secundaria (ventana modal) para crear o editar un socio.
 * Valida los datos y, si son correctos, ejecuta la acción de guardado que le
 * entrega el controlador principal. Si el guardado falla (ej. RUT duplicado),
 * muestra el error dentro del formulario y la ventana sigue abierta.
 */
public class FormularioSocioController {

    /** Acción de guardado que entrega el controlador principal (guardar o actualizar). */
    @FunctionalInterface
    public interface AccionGuardar {
        void ejecutar(Socio socio) throws SocioDuplicadoException, AccesoDatosException;
    }

    @FXML private Label lblTitulo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<Plan> cmbPlan;
    @FXML private Label lblError;

    private AccionGuardar accion;
    private boolean guardado = false;

    /** JavaFX lo ejecuta al cargar la vista: estado inicial y limpieza del mensaje al escribir. */
    @FXML
    private void initialize() {
        lblError.setText("");
        for (TextField campo : List.of(txtRut, txtNombre, txtApellido, txtCorreo, txtTelefono)) {
            campo.textProperty().addListener((obs, anterior, nuevo) -> lblError.setText(""));
        }
    }

    /** Prepara el formulario. Si socio es null, es un alta; si no, es una edición. */
    public void inicializar(Socio socio, List<Plan> planes, AccionGuardar accion) {
        this.accion = accion;
        cmbPlan.setItems(FXCollections.observableArrayList(planes));

        if (socio == null) {
            lblTitulo.setText("Nuevo socio");
            dpFecha.setValue(LocalDate.now());
        } else {
            lblTitulo.setText("Editar socio");
            txtRut.setText(socio.getRut());
            txtRut.setDisable(true);               // la clave primaria no se edita
            txtNombre.setText(socio.getNombre());
            txtApellido.setText(socio.getApellido());
            txtCorreo.setText(socio.getCorreo());
            txtTelefono.setText(socio.getTelefono());
            dpFecha.setValue(socio.getFechaInscripcion());
            planes.stream()
                  .filter(p -> p.getId() == socio.getPlan().getId())
                  .findFirst()
                  .ifPresent(cmbPlan::setValue);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");

        String rut = Validador.normalizarRut(txtRut.getText());
        List<String> errores = Validador.validarSocio(
                rut, txtNombre.getText(), txtApellido.getText(), txtCorreo.getText(),
                txtTelefono.getText(), dpFecha.getValue(), cmbPlan.getValue());

        if (!errores.isEmpty()) {
            lblError.setText(String.join("\n", errores));
            return;
        }

        Socio socio = new Socio(
                rut,
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                txtCorreo.getText().trim(),
                txtTelefono.getText().replace(" ", ""),
                dpFecha.getValue(),
                cmbPlan.getValue());

        try {
            accion.ejecutar(socio);
            guardado = true;
            cerrar();
        } catch (SocioDuplicadoException e) {
            lblError.setText("• " + e.getMessage());
        } catch (AccesoDatosException e) {
            lblError.setText("• " + e.getMessage() + " Revisa que MySQL esté encendido en XAMPP.");
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtRut.getScene().getWindow()).close();
    }
}
