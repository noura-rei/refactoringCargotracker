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
- service/     CargoService (interface), InMemoryCargoService (works now), RestCargoService (TODO)
- App.java     composition root: chooses the service, injects it into the controller
