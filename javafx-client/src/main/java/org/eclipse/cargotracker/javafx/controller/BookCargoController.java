package org.eclipse.cargotracker.javafx.controller;

import java.time.LocalDate;
import java.util.List;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.eclipse.cargotracker.javafx.model.CargoListModel;
import org.eclipse.cargotracker.javafx.model.CargoSummary;
import org.eclipse.cargotracker.javafx.service.CargoService;

/** Controller of the "book a cargo" screen: reacts to the user, calls the service, updates the model. */
public class BookCargoController {

  // UN/LOCODEs of the project's sample locations (check them against SampleLocations).
  private static final String[] LOCATIONS = {
    "CNHKG", "AUMEL", "SESTO", "FIHEL", "USCHI", "JNTKO", "DEHAM", "CNSHA", "NLRTM", "SEGOT",
    "CNHGH", "USNYC", "USDAL"
  };

  private final CargoService service;
  private final CargoListModel model;

  @FXML private ComboBox<String> originBox;
  @FXML private ComboBox<String> destinationBox;
  @FXML private DatePicker deadlinePicker;
  @FXML private Button bookButton;
  @FXML private Label statusLabel;
  @FXML private TableView<CargoSummary> cargoTable;
  @FXML private TableColumn<CargoSummary, String> idColumn;
  @FXML private TableColumn<CargoSummary, String> originColumn;
  @FXML private TableColumn<CargoSummary, String> destinationColumn;
  @FXML private TableColumn<CargoSummary, String> deadlineColumn;

  // Dependencies are injected by the controller factory in App (no static singletons).
  public BookCargoController(CargoService service, CargoListModel model) {
    this.service = service;
    this.model = model;
  }

  /** Called by JavaFX after the FXML fields have been injected. */
  @FXML
  private void initialize() {
    originBox.getItems().addAll(LOCATIONS);
    destinationBox.getItems().addAll(LOCATIONS);
    deadlinePicker.setValue(LocalDate.now().plusMonths(3));

    idColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().trackingId()));
    originColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().origin()));
    destinationColumn.setCellValueFactory(
        c -> new ReadOnlyStringWrapper(c.getValue().destination()));
    deadlineColumn.setCellValueFactory(
        c -> new ReadOnlyStringWrapper(c.getValue().arrivalDeadline().toString()));

    cargoTable.setItems(model.getCargos()); // binding: the table follows the model
    loadCargos();
  }

  private void loadCargos() {
    Task<List<CargoSummary>> task =
        new Task<>() {
          @Override
          protected List<CargoSummary> call() {
            return service.listCargos();
          }
        };
    task.setOnSucceeded(
        e -> {
          model.getCargos().setAll(task.getValue());
          statusLabel.setText("Loaded " + task.getValue().size() + " cargos.");
          bookButton.setDisable(false);
        });
    task.setOnFailed(
        e -> {
          statusLabel.setText("Error: " + task.getException().getMessage());
          bookButton.setDisable(false);
        });

    bookButton.setDisable(true);
    statusLabel.setText("Loading cargos...");
    Thread thread = new Thread(task, "load-cargos");
    thread.setDaemon(true);
    thread.start();
  }

  @FXML
  private void onBook() {
    String origin = originBox.getValue();
    String destination = destinationBox.getValue();
    LocalDate deadline = deadlinePicker.getValue();

    String error = validate(origin, destination, deadline);
    if (error != null) {
      statusLabel.setText(error);
      return;
    }

    // Never call a server on the JavaFX thread: it would freeze the window.
    Task<String> task =
        new Task<>() {
          @Override
          protected String call() {
            return service.bookCargo(origin, destination, deadline);
          }
        };
    task.setOnSucceeded(
        e -> {
          String trackingId = task.getValue();
          model.add(new CargoSummary(trackingId, origin, destination, deadline));
          statusLabel.setText("Cargo booked: " + trackingId);
          bookButton.setDisable(false);
        });
    task.setOnFailed(
        e -> {
          statusLabel.setText("Error: " + task.getException().getMessage());
          bookButton.setDisable(false);
        });

    bookButton.setDisable(true);
    statusLabel.setText("Booking...");
    Thread thread = new Thread(task, "book-cargo");
    thread.setDaemon(true);
    thread.start();
  }

  /** Returns an error message, or null when the input is valid. */
  static String validate(String origin, String destination, LocalDate deadline) {
    if (origin == null || destination == null) {
      return "Choose an origin and a destination.";
    }
    if (origin.equals(destination)) {
      return "Origin and destination must be different.";
    }
    if (deadline == null || !deadline.isAfter(LocalDate.now())) {
      return "The arrival deadline must be in the future.";
    }
    return null;
  }
}
