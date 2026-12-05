package org.eclipse.cargotracker.javafx;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.eclipse.cargotracker.javafx.controller.BookCargoController;
import org.eclipse.cargotracker.javafx.model.CargoListModel;
import org.eclipse.cargotracker.javafx.service.CargoService;
import org.eclipse.cargotracker.javafx.service.InMemoryCargoService;

/** Composition root: the only place that knows which implementations are used. */
public class App extends Application {

  @Override
  public void start(Stage stage) throws IOException {
    // Switch to: new RestCargoService("http://localhost:8080/cargo-tracker/rest") once implemented.
    CargoService service = new InMemoryCargoService();
    CargoListModel model = new CargoListModel();

    FXMLLoader loader =
        new FXMLLoader(
            App.class.getResource("/org/eclipse/cargotracker/javafx/view/book-cargo-view.fxml"));
    loader.setControllerFactory(type -> new BookCargoController(service, model));
    Parent root = loader.load();

    stage.setTitle("Cargo Tracker");
    stage.setScene(new Scene(root, 640, 480));
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
