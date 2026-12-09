package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import repository.CompradorRepository;
import repository.OrdenSelloRepository;
import javafx.stage.Stage;
import model.Comprador;
import model.OrdenSello;
import model.SelloManual;
import model.SelloAutomatico;


public class RegistroController {
    private OrdenSello ordenSeleccionada;

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtDescripcion;

    @FXML
    private TextField txtCantidad;

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private TextField txtCodigoComprador;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtCorreo;

    @FXML
    private VBox panelManual;

    @FXML
    private TextField txtCaracteres;

    @FXML
    private ComboBox<String> cmbMaterial;

    @FXML
    private VBox panelAutomatico;

    @FXML
    private ComboBox<String> cmbTamaño;

    @FXML
    private ComboBox<String> cmbTinta;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnCancelar;
    private OrdenSelloRepository ordenRepository;
    private CompradorRepository compradorRepository;

    @FXML
    public void initialize() {

        cmbEstado.getItems().addAll(
                "Pendiente", "En proceso", "Finalizada");

        cmbTipo.getItems().addAll(
                "Manual", "Automatico");

        cmbMaterial.getItems().addAll(
                "goma", "polimero");

        cmbTamaño.getItems().addAll(
                "pequeño", "grande");

        cmbTinta.getItems().addAll(
                "negra", "color");
        panelManual.setVisible(false);
        panelManual.setManaged(false);

        panelAutomatico.setVisible(false);
        panelAutomatico.setManaged(false);
    }
    @FXML
    private void cambiarTipo() {

        String tipo = cmbTipo.getValue();

        if ("Manual".equals(tipo)) {

            panelManual.setVisible(true);
            panelManual.setManaged(true);

            panelAutomatico.setVisible(false);
            panelAutomatico.setManaged(false);

        } else if ("Automatico".equals(tipo)) {

            panelManual.setVisible(false);
            panelManual.setManaged(false);

            panelAutomatico.setVisible(true);
            panelAutomatico.setManaged(true);
        }
    }
    public void configurarRepositorios(
            OrdenSelloRepository ordenRepository,
            CompradorRepository compradorRepository) {

        this.ordenRepository = ordenRepository;
        this.compradorRepository = compradorRepository;
    }

    @FXML
    private void cancelar() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }
    @FXML
    private void guardarOrden() {
        try {
            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            int cantidad = Integer.parseInt(txtCantidad.getText());
            String estado = cmbEstado.getValue();
            String tipo = cmbTipo.getValue();

            String codigoComprador = txtCodigoComprador.getText().trim();

            Comprador comprador =
                    compradorRepository.buscarPorCodigo(codigoComprador);

            boolean compradorNuevo = false;

            if (comprador == null) {
                comprador = new Comprador(
                        codigoComprador,
                        txtNombre.getText().trim(),
                        txtCorreo.getText().trim());

                compradorNuevo = true;
            }

            OrdenSello orden;

            if ("Manual".equals(tipo)) {

                int caracteres = Integer.parseInt(txtCaracteres.getText());
                String material = cmbMaterial.getValue();

                orden = new SelloManual(codigo, descripcion,
                        cantidad, estado, comprador,
                        caracteres, material);

            } else if ("Automatico".equals(tipo)) {

                String tamaño = cmbTamaño.getValue();
                String tinta = cmbTinta.getValue();

                orden = new SelloAutomatico(codigo, descripcion,
                        cantidad, estado, comprador,
                        tamaño, tinta);

            } else {
                throw new IllegalArgumentException(
                        "Debe seleccionar un tipo de sello");
            }

            if (compradorNuevo) {
                compradorRepository.guardar(comprador);
            }

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);

            if (ordenSeleccionada == null) {

                ordenRepository.guardar(orden);
                alerta.setContentText("Orden registrada correctamente");

            } else {

                ordenRepository.actualizar(orden);
                alerta.setContentText("Orden actualizada correctamente");
            }

            alerta.showAndWait();

            cancelar();
        } catch (NumberFormatException e) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setContentText("Debe ingresar valores numericos validos");
            alerta.showAndWait();

        } catch (Exception e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }
    public void cargarOrden(OrdenSello orden) {

        ordenSeleccionada = orden;

        txtCodigo.setText(orden.getCodigo());
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadUnidades()));
        cmbEstado.setValue(orden.getEstado());

        txtCodigoComprador.setText(orden.getComprador().getCodigo());
        txtNombre.setText(orden.getComprador().getNombre());
        txtCorreo.setText(orden.getComprador().getCorreo());

        if (orden instanceof SelloManual) {

            SelloManual manual = (SelloManual) orden;

            cmbTipo.setValue("Manual");
            txtCaracteres.setText(String.valueOf(manual.getCaracteres()));
            cmbMaterial.setValue(manual.getMaterial());

        } else if (orden instanceof SelloAutomatico) {

            SelloAutomatico automatico = (SelloAutomatico) orden;

            cmbTipo.setValue("Automatico");
            cmbTamaño.setValue(automatico.getTamaño());
            cmbTinta.setValue(automatico.getTinta());
        }

        cambiarTipo();

        txtCodigo.setEditable(false);
        cmbTipo.setDisable(true);
    }
    @FXML
    private void buscarComprador() {
        try {
            String codigo = txtCodigoComprador.getText().trim();
            Comprador comprador = compradorRepository.buscarPorCodigo(codigo);

            if (comprador != null) {
                txtNombre.setText(comprador.getNombre());
                txtCorreo.setText(comprador.getCorreo());
            } else {
                txtNombre.clear();
                txtCorreo.clear();
            }

        } catch (Exception e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }
}