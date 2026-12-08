package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import controller.MainController;
import dao.CompradorMySQLDAO;
import dao.OrdenSelloMySQLDAO;
import repository.CompradorRepository;
import repository.OrdenSelloRepository;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/hello-view.fxml"));

        Scene scene = new Scene(loader.load(), 945, 525);

        CompradorRepository compradorRepository =
                new CompradorRepository(new CompradorMySQLDAO());

        OrdenSelloRepository ordenRepository =
                new OrdenSelloRepository(new OrdenSelloMySQLDAO());

        MainController controller = loader.getController();

        controller.configurarRepositorios(
                ordenRepository, compradorRepository);

        stage.setTitle("SelloCraft");
        stage.setScene(scene);
        stage.show();
    }
}