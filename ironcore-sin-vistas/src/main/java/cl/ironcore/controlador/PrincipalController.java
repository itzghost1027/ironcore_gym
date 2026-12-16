package cl.ironcore.controlador;

import cl.ironcore.Dependencias;
import cl.ironcore.excepciones.AccesoDatosException;
import cl.ironcore.modelo.Plan;
import cl.ironcore.modelo.Socio;
import cl.ironcore.repository.SocioRepository;
import cl.ironcore.util.Formato;
import cl.ironcore.util.Reportes;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Controlador de la vista principal: tabla de socios con filtro en tiempo real
 * y CRUD completo. Solo habla con SocioRepository, nunca con JDBC.
 */
public class PrincipalController {

    @FXML private TextField txtFiltro;
    @FXML private TableView<Socio> tablaSocios;
    @FXML private TableColumn<Socio, String> colRut;
    @FXML private TableColumn<Socio, String> colNombre;
    @FXML private TableColumn<Socio, String> colApellido;
    @FXML private TableColumn<Socio, String> colCorreo;
    @FXML private TableColumn<Socio, String> colPlan;
    @FXML private TableColumn<Socio, String> colMonto;
    @FXML private Label lblResumen;

    private final SocioRepository repositorio = Dependencias.socios();
    private final ObservableList<Socio> socios = FXCollections.observableArrayList();
    private FilteredList<Socio> sociosFiltrados;

    /** JavaFX lo llama automáticamente después de inyectar los campos @FXML. */
    @FXML
    private void initialize() {
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colApellido.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApellido()));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreo()));
        colPlan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlan().getNombre()));
        // Polimorfismo: cada Plan calcula su monto a su manera
        colMonto.setCellValueFactory(c ->
                new SimpleStringProperty(Formato.moneda(c.getValue().getPlan().calcularCuota())));

        // Filtro en tiempo real: lista base -> filtrada -> ordenable -> tabla
        sociosFiltrados = new FilteredList<>(socios, s -> true);
        SortedList<Socio> ordenados = new SortedList<>(sociosFiltrados);
        ordenados.comparatorProperty().bind(tablaSocios.comparatorProperty());
        tablaSocios.setItems(ordenados);

        txtFiltro.textProperty().addListener((obs, anterior, texto) -> {
            String criterio = texto == null ? "" : texto.trim().toLowerCase();
            sociosFiltrados.setPredicate(s -> criterio.isEmpty() || coincide(s, criterio));
            actualizarResumen();
        });

        // Doble clic sobre una fila = editar
        tablaSocios.setRowFactory(tv -> {
            TableRow<Socio> fila = new TableRow<>();
            fila.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirFormulario(fila.getItem());
                }
            });
            return fila;
        });

        cargarSocios();
    }

    private boolean coincide(Socio s, String criterio) {
        return s.getRut().toLowerCase().contains(criterio)
                || s.getNombre().toLowerCase().contains(criterio)
                || s.getApellido().toLowerCase().contains(criterio)
                || s.getPlan().getNombre().toLowerCase().contains(criterio);
    }

    // ------------------------- acciones de los botones -------------------------

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Socio seleccionado = tablaSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selecciona un socio",
                    "Primero elige un socio de la tabla para editarlo.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Socio seleccionado = tablaSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selecciona un socio",
                    "Primero elige un socio de la tabla para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar a " + seleccionado.getNombreCompleto() + " (" + seleccionado.getRut() + ")?\n"
                + "También se borrarán sus pagos e inscripciones a clases.",
                ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminar(seleccionado.getRut());
                cargarSocios();
            } catch (AccesoDatosException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }

    @FXML
    private void onActualizar() {
        cargarSocios();
    }

    /** Navega a la vista de clases e inscripciones. */
    @FXML
    private void onClases() {
        abrirVentana("clases.fxml", "Clases e inscripciones", null);
    }

    /** Navega a la vista de pagos del socio seleccionado, entregándole ese socio. */
    @FXML
    private void onPagos() {
        Socio seleccionado = tablaSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selecciona un socio",
                    "Primero elige un socio de la tabla para ver o registrar sus pagos.");
            return;
        }
        abrirVentana("pagos.fxml", "Pagos de " + seleccionado.getNombreCompleto(),
                controlador -> ((PagosController) controlador).inicializar(seleccionado));
    }

    // ------------------------------- lógica interna -------------------------------

    private void cargarSocios() {
        try {
            socios.setAll(repositorio.listarSocios());
            actualizarResumen();
        } catch (AccesoDatosException e) {
            socios.clear();
            actualizarResumen();
            mostrarAlerta(Alert.AlertType.ERROR, "Sin conexión con la base de datos",
                    e.getMessage() + "\n\nRevisa que MySQL esté encendido en XAMPP y que hayas "
                    + "ejecutado sql/gimnasio.sql en phpMyAdmin.");
        }
    }

    /** Abre la ventana modal. Si socio es null crea uno nuevo; si no, edita el indicado. */
    private void abrirFormulario(Socio socio) {
        try {
            List<Plan> planes = repositorio.listarPlanes();

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/ironcore/vista/formulario_socio.fxml"));
            Parent raiz = loader.load();

            FormularioSocioController formulario = loader.getController();
            formulario.inicializar(socio, planes,
                    socio == null ? repositorio::guardar : repositorio::actualizar);

            Stage ventana = new Stage();
            ventana.setTitle(socio == null ? "Nuevo socio" : "Editar socio");
            ventana.initOwner(tablaSocios.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(raiz));
            ventana.setResizable(false);
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                cargarSocios();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario: " + e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    /**
     * Abre otra vista en una ventana modal. El inicializador (opcional) recibe el controlador
     * de esa vista para pasarle datos antes de mostrarla.
     */
    private void abrirVentana(String archivoFxml, String titulo, Consumer<Object> inicializador) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/ironcore/vista/" + archivoFxml));
            Parent raiz = loader.load();
            if (inicializador != null) {
                inicializador.accept(loader.getController());
            }
            Stage ventana = new Stage();
            ventana.setTitle(titulo);
            ventana.initOwner(tablaSocios.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();
            cargarSocios();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir la vista: " + e.getMessage());
        }
    }

    /** Resumen del pie: socios visibles en la tabla, recaudación proyectada y conteo por tipo de plan. */
    private void actualizarResumen() {
        List<Socio> visibles = new ArrayList<>(sociosFiltrados);
        double total = Reportes.recaudacionProyectada(visibles);
        Map<String, Integer> porTipo = Reportes.contarPorTipoPlan(visibles);
        lblResumen.setText(visibles.size() + " socio(s) " + porTipo
                + " · Recaudación proyectada: " + Formato.moneda(total));
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
