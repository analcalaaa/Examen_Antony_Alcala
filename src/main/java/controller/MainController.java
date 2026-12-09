package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import model.OrdenSello;
import repository.OrdenSelloRepository;
import repository.CompradorRepository;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.util.Callback;

public class MainController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<OrdenSello> tblOrdenes;

    @FXML
    private TableColumn<OrdenSello, String> colCodigo;

    @FXML
    private TableColumn<OrdenSello, String> colDescripcion;

    @FXML
    private TableColumn<OrdenSello, String> colComprador;

    @FXML
    private TableColumn<OrdenSello, String> colTipo;

    @FXML
    private TableColumn<OrdenSello, Integer> colCantidad;

    @FXML
    private TableColumn<OrdenSello, String> colEstado;

    @FXML
    private TableColumn<OrdenSello, Double> colValor;

    @FXML
    private Button btnRegistrar;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    private OrdenSelloRepository ordenRepository;
    private CompradorRepository compradorRepository;

    private ObservableList<OrdenSello> ordenes =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colCodigo.setCellValueFactory(
                new PropertyValueFactory<>("codigo"));

        colDescripcion.setCellValueFactory(
                new PropertyValueFactory<>("descripcion"));

        colComprador.setCellValueFactory(
                new PropertyValueFactory<>("nombreComprador"));

        colTipo.setCellValueFactory(
                new PropertyValueFactory<>("tipo"));

        colCantidad.setCellValueFactory(
                new PropertyValueFactory<>("cantidadUnidades"));

        colEstado.setCellValueFactory(
                new PropertyValueFactory<>("estado"));

        colValor.setCellValueFactory(
                new PropertyValueFactory<>("valor"));

        tblOrdenes.setItems(ordenes);

        txtBuscar.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable,
                                String anterior, String nuevo) {
                buscarOrdenes();
            }

        });configurarColores();
    }

    public void configurarRepositorios(
            OrdenSelloRepository ordenRepository,
            CompradorRepository compradorRepository) {

        this.ordenRepository = ordenRepository;
        this.compradorRepository = compradorRepository;

        cargarOrdenes();
    }

    private void cargarOrdenes() {
        try {
            ordenes.setAll(ordenRepository.listar());
        } catch (Exception e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }

    private void buscarOrdenes() {
        if (ordenRepository != null) {
            try {
                String busqueda = txtBuscar.getText().trim();

                if (busqueda.isEmpty()) {
                    ordenes.setAll(ordenRepository.listar());
                } else {
                    ordenes.setAll(ordenRepository.listar(busqueda));
                }

            } catch (Exception e) {
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setContentText(e.getMessage());
                alerta.showAndWait();
            }
        }
    }
    @FXML
    private void eliminarOrden() {

        OrdenSello seleccionada =
                tblOrdenes.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setContentText("Debe seleccionar una orden");
            alerta.showAndWait();
        } else {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Eliminar orden");
            confirmacion.setContentText("¿Desea eliminar la orden seleccionada?");
            confirmacion.showAndWait();

            if (confirmacion.getResult() == ButtonType.OK) {
                try {
                    ordenRepository.eliminar(seleccionada.getCodigo());
                    buscarOrdenes();
                } catch (Exception e) {
                    Alert alerta = new Alert(Alert.AlertType.ERROR);
                    alerta.setContentText(e.getMessage());
                    alerta.showAndWait();
                }
            }
        }
    }
    @FXML
    private void registrarOrden() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/registro-view.fxml"));

            Scene scene = new Scene(loader.load());

            RegistroController controller = loader.getController();

            controller.configurarRepositorios(
                    ordenRepository, compradorRepository);

            Stage ventana = new Stage();
            ventana.setTitle("Registrar orden");
            ventana.setScene(scene);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            buscarOrdenes();

        } catch (Exception e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }
    @FXML
    private void editarOrden() {

        OrdenSello seleccionada =
                tblOrdenes.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {

            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setContentText("Debe seleccionar una orden");
            alerta.showAndWait();

        } else {

            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/registro-view.fxml"));

                Scene scene = new Scene(loader.load());

                RegistroController controller = loader.getController();

                controller.configurarRepositorios(
                        ordenRepository, compradorRepository);

                controller.cargarOrden(seleccionada);

                Stage ventana = new Stage();
                ventana.setTitle("Editar orden");
                ventana.setScene(scene);
                ventana.initModality(Modality.APPLICATION_MODAL);
                ventana.showAndWait();

                buscarOrdenes();

            } catch (Exception e) {
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setContentText(e.getMessage());
                alerta.showAndWait();
            }
        }
    }
    private void configurarColores() {

        tblOrdenes.setRowFactory(
                new Callback<TableView<OrdenSello>, TableRow<OrdenSello>>() {

                    @Override
                    public TableRow<OrdenSello> call(TableView<OrdenSello> tabla) {

                        return new TableRow<OrdenSello>() {

                            @Override
                            protected void updateItem(OrdenSello orden, boolean vacia) {

                                super.updateItem(orden, vacia);

                                getStyleClass().removeAll(
                                        "pendiente", "en-proceso", "finalizada");

                                if (!vacia && orden != null) {

                                    if ("Pendiente".equals(orden.getEstado())) {
                                        getStyleClass().add("pendiente");

                                    } else if ("En proceso".equals(orden.getEstado())) {
                                        getStyleClass().add("en-proceso");

                                    } else if ("Finalizada".equals(orden.getEstado())) {
                                        getStyleClass().add("finalizada");
                                    }
                                }
                            }
                        };
                    }
                });
    }
}