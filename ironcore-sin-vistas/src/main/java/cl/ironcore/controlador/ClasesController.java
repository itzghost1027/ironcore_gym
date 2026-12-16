package cl.ironcore.controlador;

import cl.ironcore.Dependencias;
import cl.ironcore.excepciones.AccesoDatosException;
import cl.ironcore.excepciones.CupoLlenoException;
import cl.ironcore.excepciones.InscripcionDuplicadaException;
import cl.ironcore.modelo.Clase;
import cl.ironcore.modelo.Socio;
import cl.ironcore.repository.ClaseRepository;
import cl.ironcore.repository.SocioRepository;
import cl.ironcore.util.Reportes;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Vista de clases: muestra cupos, los inscritos de cada clase y permite inscribir o retirar socios. */
public class ClasesController {

    @FXML private TableView<Clase> tablaClases;
    @FXML private TableColumn<Clase, String> colClase;
    @FXML private TableColumn<Clase, String> colHorario;
    @FXML private TableColumn<Clase, String> colEntrenador;
    @FXML private TableColumn<Clase, String> colCupos;
    @FXML private TableView<Socio> tablaInscritos;
    @FXML private TableColumn<Socio, String> colInsRut;
    @FXML private TableColumn<Socio, String> colInsNombre;
    @FXML private TableColumn<Socio, String> colInsPlan;
    @FXML private ComboBox<Socio> cmbSocios;
    @FXML private Label lblMensaje;

    private final ClaseRepository claseRepositorio = Dependencias.clases();
    private final SocioRepository socioRepositorio = Dependencias.socios();

    private final ObservableList<Clase> clases = FXCollections.observableArrayList();
    private final ObservableList<Socio> inscritos = FXCollections.observableArrayList();

    /** Índice RUT -> Socio con todos los socios del gimnasio. */
    private Map<String, Socio> sociosPorRut;

    @FXML
    private void initialize() {
        colClase.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colHorario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHorario()));
        colEntrenador.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getEntrenador().getNombreCompleto()));
        colCupos.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getInscritos().size() + " / " + c.getValue().getCupoMax()));
        tablaClases.setItems(clases);

        colInsRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colInsNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colInsPlan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlan().getNombre()));
        tablaInscritos.setItems(inscritos);

        // al cambiar la clase seleccionada se actualizan inscritos y lista de socios disponibles
        tablaClases.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, nueva) -> mostrarDetalle(nueva));

        try {
            sociosPorRut = Reportes.indexarPorRut(socioRepositorio.listarSocios());
        } catch (AccesoDatosException e) {
            sociosPorRut = Map.of();
            mostrar(e.getMessage(), true);
        }
        cargarClases(null);
    }

    @FXML
    private void onInscribir() {
        Clase clase = tablaClases.getSelectionModel().getSelectedItem();
        Socio socio = cmbSocios.getValue();
        if (clase == null || socio == null) {
            mostrar("Selecciona una clase y un socio para inscribir.", true);
            return;
        }
        try {
            claseRepositorio.inscribir(clase, socio);
            cargarClases(clase.getId());
            mostrar(socio.getNombreCompleto() + " quedó inscrito en \"" + clase.getNombre() + "\".", false);
        } catch (CupoLlenoException | InscripcionDuplicadaException e) {
            mostrar(e.getMessage(), true);
        } catch (AccesoDatosException e) {
            mostrar(e.getMessage(), true);
        }
    }

    @FXML
    private void onRetirar() {
        Clase clase = tablaClases.getSelectionModel().getSelectedItem();
        Socio socio = tablaInscritos.getSelectionModel().getSelectedItem();
        if (clase == null || socio == null) {
            mostrar("Selecciona una clase y, en la tabla de inscritos, el socio que quieres retirar.", true);
            return;
        }
        try {
            claseRepositorio.retirar(clase, socio);
            cargarClases(clase.getId());
            mostrar(socio.getNombreCompleto() + " fue retirado de \"" + clase.getNombre() + "\".", false);
        } catch (AccesoDatosException e) {
            mostrar(e.getMessage(), true);
        }
    }

    @FXML
    private void onCerrar() {
        ((Stage) tablaClases.getScene().getWindow()).close();
    }

    // ------------------------------- apoyo -------------------------------

    /** Recarga las clases desde la BD y vuelve a seleccionar la que estaba (si hay). */
    private void cargarClases(Integer idASeleccionar) {
        try {
            clases.setAll(claseRepositorio.listarClases());
        } catch (AccesoDatosException e) {
            clases.clear();
            mostrar(e.getMessage(), true);
            return;
        }
        Clase aSeleccionar = null;
        if (idASeleccionar != null) {
            for (Clase c : clases) {
                if (c.getId() == idASeleccionar) {
                    aSeleccionar = c;
                }
            }
        }
        if (aSeleccionar != null) {
            tablaClases.getSelectionModel().select(aSeleccionar);
        } else {
            tablaClases.getSelectionModel().clearSelection();
            mostrarDetalle(null);
        }
    }

    private void mostrarDetalle(Clase clase) {
        inscritos.setAll(clase == null ? List.<Socio>of() : clase.getInscritos());

        // Solo se ofrecen los socios que todavía no están inscritos (Set.contains)
        List<Socio> disponibles = new ArrayList<>();
        for (Socio socio : sociosPorRut.values()) {
            if (clase == null || !clase.getInscritos().contains(socio)) {
                disponibles.add(socio);
            }
        }
        cmbSocios.setItems(FXCollections.observableArrayList(disponibles));
    }

    private void mostrar(String mensaje, boolean error) {
        lblMensaje.getStyleClass().removeAll("ok", "error");
        lblMensaje.getStyleClass().add(error ? "error" : "ok");
        lblMensaje.setText(mensaje);
    }
}
