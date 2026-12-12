package cl.duoc.lspd.controller;

import cl.duoc.lspd.dao.CasoPolicialDAO;
import cl.duoc.lspd.dao.CasoPolicialDAOImpl;
import cl.duoc.lspd.dao.InvolucradoDAO;
import cl.duoc.lspd.dao.InvolucradoDAOImpl;
import cl.duoc.lspd.dao.PersistenciaException;
import cl.duoc.lspd.model.Capturable;
import cl.duoc.lspd.model.CasoPolicial;
import cl.duoc.lspd.model.Delincuente;
import cl.duoc.lspd.model.Involucrado;
import cl.duoc.lspd.model.Oficial;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;


public class MainController {

    private final InvolucradoDAO dao = new InvolucradoDAOImpl();
    private final CasoPolicialDAO casoDao = new CasoPolicialDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<CasoPolicial> cbCaso;
    @FXML private TextField txtCodigoFicha;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private CheckBox chkPortaArma;

    @FXML private TextField txtNivelBusqueda;
    @FXML private ComboBox<String> cbNivelPeligro;

    @FXML private ComboBox<String> cbRango;
    @FXML private TextField txtNivelRespeto;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TextField txtCodigoCaso;
    @FXML private TextField txtNombreOperativo;
    @FXML private ComboBox<String> cbZona;

    @FXML private TableView<Involucrado> tabla;
    @FXML private TableColumn<Involucrado, String> colCodigoFicha;
    @FXML private TableColumn<Involucrado, String> colTipo;
    @FXML private TableColumn<Involucrado, String> colNombre;
    @FXML private TableColumn<Involucrado, Integer> colEdad;
    @FXML private TableColumn<Involucrado, String> colCaso;
    @FXML private TableColumn<Involucrado, String> colEstado;
    @FXML private TableColumn<Involucrado, String> colMonto;

    @FXML private Label lblMensaje;

    private Involucrado involucradoEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Delincuente.TIPO, Oficial.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbNivelPeligro.setItems(FXCollections.observableArrayList(
                Delincuente.PELIGRO_BAJO,
                Delincuente.PELIGRO_MEDIO,
                Delincuente.PELIGRO_ALTO,
                Delincuente.PELIGRO_EXTREMO));

        cbRango.setItems(FXCollections.observableArrayList(
                Oficial.RANGO_CADETE,
                Oficial.RANGO_SARGENTO,
                Oficial.RANGO_TENIENTE,
                Oficial.RANGO_CAPITAN));

        cbZona.setItems(FXCollections.observableArrayList(
                CasoPolicial.ZONA_LOS_SANTOS,
                CasoPolicial.ZONA_BLAINE_COUNTY,
                CasoPolicial.ZONA_PALETO_BAY));

        colCodigoFicha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoFicha()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEdad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEdad()));
        colCaso.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoCaso()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colMonto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMonto(c.getValue().calcularMontoOperativo())));
        tabla.setPlaceholder(new Label("No hay involucrados registrados."));

        cargarCasos();
        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrarCaso() {
        CasoPolicial caso;
        try {
            caso = new CasoPolicial(
                    txtCodigoCaso.getText(),
                    txtNombreOperativo.getText(),
                    cbZona.getValue());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            casoDao.insertar(caso);
            cargarCasos();
            txtCodigoCaso.clear();
            txtNombreOperativo.clear();
            cbZona.setValue(null);
            mostrarExito("Caso " + caso.getCodigoCaso() + " registrado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Involucrado involucrado;
        try {
            involucrado = crearInvolucradoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (involucradoEnEdicion == null) {
                dao.insertar(involucrado);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(involucrado) + " registrado correctamente.");
            } else {
                involucrado.setId(involucradoEnEdicion.getId());
                dao.actualizar(involucrado);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(involucrado) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Involucrado seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un involucrado de la tabla para editar.");
            return;
        }
        involucradoEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        seleccionarCasoEnCombo(seleccionado.getCodigoCaso());
        txtCodigoFicha.setText(seleccionado.getCodigoFicha());
        txtNombre.setText(seleccionado.getNombre());
        txtEdad.setText(String.valueOf(seleccionado.getEdad()));
        chkPortaArma.setSelected(seleccionado.isPortaArma());

        if (seleccionado instanceof Delincuente delincuente) {
            txtNivelBusqueda.setText(String.valueOf(delincuente.getNivelBusqueda()));
            cbNivelPeligro.setValue(delincuente.getNivelPeligro());
        } else if (seleccionado instanceof Oficial oficial) {
            cbRango.setValue(oficial.getRango());
            txtNivelRespeto.setText(String.valueOf(oficial.getNivelRespeto()));
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando a " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onAvanzarEstado() {
        if (!hayDao()) {
            return;
        }
        Involucrado seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un involucrado de la tabla para avanzar su estado.");
            return;
        }
        try {
            seleccionado.avanzarEstado();
            dao.actualizar(seleccionado);
            cargarTabla();
            mostrarExito(describir(seleccionado) + " pasó al estado: " + seleccionado.getEstado() + ".");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onOrdenCaptura() {
        Involucrado seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un delincuente de la tabla para generar la orden de captura.");
            return;
        }
        if (seleccionado instanceof Capturable capturable) {
            mostrarInfo(capturable.generarOrdenCaptura());
        } else {
            mostrarError("Solo los delincuentes pueden recibir una orden de captura.");
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Involucrado seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un involucrado de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (involucradoEnEdicion != null && involucradoEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarCasos() {
        try {
            cbCaso.setItems(FXCollections.observableArrayList(casoDao.obtenerTodos()));
        } catch (PersistenciaException e) {
            cbCaso.getItems().clear();
            mostrarError("Error al cargar los casos policiales: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de InvolucradoDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Involucrado crearInvolucradoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de involucrado.");
        }
        CasoPolicial casoSeleccionado = cbCaso.getValue();
        if (casoSeleccionado == null) {
            throw new IllegalArgumentException("Selecciona un caso policial.");
        }

        String codigoFicha = txtCodigoFicha.getText();
        String nombre = txtNombre.getText();
        int edad = leerEntero(txtEdad.getText(), "La edad debe ser un número entero.");
        boolean portaArma = chkPortaArma.isSelected();

        String estado;
        if (involucradoEnEdicion == null) {
            estado = Involucrado.ESTADO_REGISTRADO;
        } else {
            estado = involucradoEnEdicion.getEstado();
        }
        String codigoCaso = casoSeleccionado.getCodigoCaso();

        if (Delincuente.TIPO.equals(tipo)) {
            int busqueda = leerEntero(txtNivelBusqueda.getText(),
                    "El nivel de búsqueda debe ser un número entero.");
            return new Delincuente(codigoFicha, nombre, edad, portaArma, estado, codigoCaso,
                    busqueda, cbNivelPeligro.getValue());
        }
        int respeto = leerEntero(txtNivelRespeto.getText(),
                "El nivel de respeto debe ser un número entero.");
        return new Oficial(codigoFicha, nombre, edad, portaArma, estado, codigoCaso,
                cbRango.getValue(), respeto);
    }

    private void seleccionarCasoEnCombo(String codigoCaso) {
        for (CasoPolicial caso : cbCaso.getItems()) {
            if (caso.getCodigoCaso().equals(codigoCaso)) {
                cbCaso.setValue(caso);
                return;
            }
        }
        cbCaso.setValue(null);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esDelincuente = Delincuente.TIPO.equals(cbTipo.getValue());
        boolean esOficial = Oficial.TIPO.equals(cbTipo.getValue());
        txtNivelBusqueda.setDisable(!esDelincuente);
        cbNivelPeligro.setDisable(!esDelincuente);
        cbRango.setDisable(!esOficial);
        txtNivelRespeto.setDisable(!esOficial);
    }

    private void limpiarFormulario() {
        involucradoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        cbCaso.setValue(null);
        txtCodigoFicha.clear();
        txtNombre.clear();
        txtEdad.clear();
        chkPortaArma.setSelected(false);
        txtNivelBusqueda.clear();
        cbNivelPeligro.setValue(null);
        cbRango.setValue(null);
        txtNivelRespeto.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Involucrado involucrado) {
        return involucrado.getNombre() + " (" + involucrado.getTipo() + ")";
    }

    private String formatearMonto(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}