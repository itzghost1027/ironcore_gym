package cl.ironcore.controlador;

import cl.ironcore.Dependencias;
import cl.ironcore.excepciones.AccesoDatosException;
import cl.ironcore.modelo.Pago;
import cl.ironcore.modelo.Plan;
import cl.ironcore.modelo.Socio;
import cl.ironcore.repository.PagoRepository;
import cl.ironcore.util.Formato;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Vista de pagos de UN socio. Recibe ese socio desde el controlador principal mediante inicializar(). */
public class PagosController {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @FXML private Label lblSocio;
    @FXML private Label lblPlan;
    @FXML private Label lblMontoPlan;
    @FXML private TextField txtDescuento;
    @FXML private Label lblMontoFinal;
    @FXML private Label lblMensaje;
    @FXML private TableView<Pago> tablaPagos;
    @FXML private TableColumn<Pago, String> colFecha;
    @FXML private TableColumn<Pago, String> colMonto;

    private final PagoRepository repositorio = Dependencias.pagos();
    private final ObservableList<Pago> pagos = FXCollections.observableArrayList();
    private Socio socio;

    @FXML
    private void initialize() {
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().format(FECHA)));
        colMonto.setCellValueFactory(c -> new SimpleStringProperty(Formato.moneda(c.getValue().getMonto())));
        tablaPagos.setItems(pagos);
        // el monto final se recalcula en cada tecla
        txtDescuento.textProperty().addListener((obs, anterior, nuevo) -> recalcularMonto());
    }

    /** Recibe el socio elegido en la vista principal y prepara la pantalla. */
    public void inicializar(Socio socio) {
        this.socio = socio;
        Plan plan = socio.getPlan();
        lblSocio.setText(socio.getNombreCompleto() + " (" + socio.getRut() + ")");
        lblPlan.setText(plan.getNombre() + " · " + plan.getTipo());
        lblMontoPlan.setText(Formato.moneda(plan.calcularCuota()));
        txtDescuento.setText("0");
        recalcularMonto();
        cargarHistorial();
    }

    @FXML
    private void onRegistrar() {
        try {
            Pago pago = new Pago(montoAPagar(), LocalDate.now(), socio);   // constructor sin id
            repositorio.registrar(pago);
            cargarHistorial();
            mostrar("Pago de " + Formato.moneda(pago.getMonto()) + " registrado.", false);
        } catch (NumberFormatException e) {
            mostrar("El descuento debe ser un número (por ejemplo 10 o 7,5).", true);
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage(), true);
        } catch (AccesoDatosException e) {
            mostrar(e.getMessage(), true);
        }
    }

    @FXML
    private void onCerrar() {
        ((Stage) tablaPagos.getScene().getWindow()).close();
    }

    // ------------------------------- apoyo -------------------------------

    /**
     * Sin descuento usa calcularCuota(); con descuento usa la versión sobrecargada
     * calcularCuota(double). Java elige cuál según los argumentos.
     */
    private double montoAPagar() {
        String texto = txtDescuento.getText() == null ? "" : txtDescuento.getText().trim().replace(',', '.');
        double descuento = texto.isEmpty() ? 0 : Double.parseDouble(texto);
        Plan plan = socio.getPlan();
        return descuento == 0 ? plan.calcularCuota() : plan.calcularCuota(descuento);
    }

    private void recalcularMonto() {
        if (socio == null) {
            return;
        }
        try {
            lblMontoFinal.setText(Formato.moneda(montoAPagar()));
        } catch (IllegalArgumentException e) {    // incluye NumberFormatException
            lblMontoFinal.setText("—");
        }
    }

    private void cargarHistorial() {
        try {
            pagos.setAll(repositorio.historial(socio));
        } catch (AccesoDatosException e) {
            pagos.clear();
            mostrar(e.getMessage(), true);
        }
    }

    private void mostrar(String mensaje, boolean error) {
        lblMensaje.getStyleClass().removeAll("ok", "error");
        lblMensaje.getStyleClass().add(error ? "error" : "ok");
        lblMensaje.setText(mensaje);
    }
}
