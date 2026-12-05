package org.eclipse.cargotracker.javafx.service;

import java.net.http.HttpClient;
import java.time.LocalDate;
import java.util.List;
import org.eclipse.cargotracker.javafx.model.CargoSummary;

/**
 * Real back end: calls the REST API of the Cargo Tracker server.
 *
 * <p>TODO (with Amina): find the endpoints in the server's "interfaces" package
 * (git grep -n "@Path" -- src/main/java), add the missing ones, then implement the two methods with
 * HttpClient + a JSON library (e.g. Gson). Base URL used by the project's pom:
 * http://localhost:8080/cargo-tracker/rest
 */
public class RestCargoService implements CargoService {

  private final HttpClient http = HttpClient.newHttpClient();
  private final String baseUrl;

  public RestCargoService(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  @Override
  public String bookCargo(
      String originUnLocode, String destinationUnLocode, LocalDate arrivalDeadline) {
    throw new UnsupportedOperationException("TODO: POST to " + baseUrl + "/<booking endpoint>");
  }

  @Override
  public List<CargoSummary> listCargos() {
    throw new UnsupportedOperationException("TODO: GET " + baseUrl + "/<list endpoint>");
  }
}
