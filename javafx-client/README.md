# Cargo Tracker - JavaFX client (MVC)

Separate Maven project: it does NOT go inside the WAR of the server.

Run (JDK 21 required):
    mvn javafx:run          (or IntelliJ: Maven tool window > Plugins > javafx > javafx:run)
Test:
    mvn test

MVC layout
- model/       CargoSummary, CargoListModel (observable list the view is bound to)
- view/        book-cargo-view.fxml (resources) - no logic
- controller/  BookCargoController - reacts to the user, calls the service, updates the model
- service/     CargoService (interface), InMemoryCargoService (for offline use), RestCargoService
- App.java     composition root: chooses the service, injects it into the controller

The app uses the server REST API at `http://localhost:8080/cargo-tracker/rest` by default.
Start the Cargo Tracker backend first. To use a different REST base URL, set
`CARGO_TRACKER_API_URL` (for example, `http://localhost:9090/cargo-tracker/rest`) before starting
the JavaFX app. The client loads the existing cargo list and sends new bookings to `/cargos`.
