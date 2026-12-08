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
        });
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
                ordenes.setAll(ordenRepository.listar(txtBuscar.getText()));
            } catch (Exception e) {
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setContentText(e.getMessage());
                alerta.showAndWait();
            }
        }
    }
}