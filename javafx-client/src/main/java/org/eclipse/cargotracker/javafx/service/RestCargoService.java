package org.eclipse.cargotracker.javafx.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.eclipse.cargotracker.javafx.model.CargoSummary;

/**
 * Calls the Cargo Tracker REST API. The base URL ends with the REST application path, for example
 * {@code http://localhost:8080/cargo-tracker/rest}.
 */
public class RestCargoService implements CargoService {

  private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(20);
  private static final DateTimeFormatter API_DATE_FORMAT =
      DateTimeFormatter.ofPattern("M/d/uuuu", Locale.US);

  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
  private final String baseUrl;

  public RestCargoService(String baseUrl) {
    if (baseUrl == null || baseUrl.isBlank()) {
      throw new IllegalArgumentException("The Cargo Tracker REST base URL is required.");
    }
    this.baseUrl = baseUrl.replaceAll("/+$", "");
  }

  @Override
  public String bookCargo(
      String originUnLocode, String destinationUnLocode, LocalDate arrivalDeadline) {
    JsonObject requestBody = new JsonObject();
    requestBody.addProperty("origin", originUnLocode);
    requestBody.addProperty("destination", destinationUnLocode);
    requestBody.addProperty("arrivalDeadline", arrivalDeadline.toString());

    HttpRequest request =
        HttpRequest.newBuilder(cargosUri())
            .timeout(REQUEST_TIMEOUT)
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
            .build();
    JsonObject response = parseObject(send(request), "booking response");
    return requiredString(response, "trackingId");
  }

  @Override
  public List<CargoSummary> listCargos() {
    HttpRequest request =
        HttpRequest.newBuilder(cargosUri())
            .timeout(REQUEST_TIMEOUT)
            .header("Accept", "application/json")
            .GET()
            .build();
    JsonArray response = parseArray(send(request), "cargo list response");
    List<CargoSummary> cargos = new ArrayList<>(response.size());
    for (JsonElement element : response) {
      if (!element.isJsonObject()) {
        throw new IllegalStateException("Cargo list response contains a non-object item.");
      }
      JsonObject cargo = element.getAsJsonObject();
      cargos.add(
          new CargoSummary(
              requiredString(cargo, "trackingId"),
              requiredString(cargo, "originCode"),
              requiredString(cargo, "finalDestinationCode"),
              parseArrivalDeadline(requiredString(cargo, "arrivalDeadline"))));
    }
    return List.copyOf(cargos);
  }

  private URI cargosUri() {
    return URI.create(baseUrl + "/cargos");
  }

  private String send(HttpRequest request) {
    try {
      HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() < 200 || response.statusCode() >= 300) {
        throw new IllegalStateException(
            "Cargo Tracker API returned HTTP "
                + response.statusCode()
                + ": "
                + errorMessage(response.body()));
      }
      return response.body();
    } catch (IOException e) {
      throw new IllegalStateException("Could not connect to the Cargo Tracker API.", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Cargo Tracker API request was interrupted.", e);
    }
  }

  private static JsonObject parseObject(String json, String responseName) {
    JsonElement response = parseJson(json, responseName);
    if (!response.isJsonObject()) {
      throw new IllegalStateException("Cargo Tracker API returned an invalid " + responseName + ".");
    }
    return response.getAsJsonObject();
  }

  private static JsonArray parseArray(String json, String responseName) {
    JsonElement response = parseJson(json, responseName);
    if (!response.isJsonArray()) {
      throw new IllegalStateException("Cargo Tracker API returned an invalid " + responseName + ".");
    }
    return response.getAsJsonArray();
  }

  private static JsonElement parseJson(String json, String responseName) {
    try {
      return JsonParser.parseString(json);
    } catch (JsonParseException e) {
      throw new IllegalStateException(
          "Cargo Tracker API returned malformed JSON for the " + responseName + ".", e);
    }
  }

  private static String requiredString(JsonObject object, String property) {
    JsonElement value = object.get(property);
    if (value == null || value.isJsonNull() || !value.isJsonPrimitive()) {
      throw new IllegalStateException(
          "Cargo Tracker API response is missing the '" + property + "' field.");
    }
    return value.getAsString();
  }

  private static LocalDate parseArrivalDeadline(String value) {
    try {
      return LocalDate.parse(value, API_DATE_FORMAT);
    } catch (DateTimeParseException e) {
      try {
        return LocalDate.parse(value);
      } catch (DateTimeParseException isoDateError) {
        throw new IllegalStateException(
            "Cargo Tracker API returned an invalid arrival deadline: " + value, isoDateError);
      }
    }
  }

  private static String errorMessage(String body) {
    try {
      JsonElement error = JsonParser.parseString(body);
      if (error.isJsonObject()) {
        JsonElement message = error.getAsJsonObject().get("message");
        if (message != null && message.isJsonPrimitive()) {
          return message.getAsString();
        }
      }
    } catch (JsonParseException ignored) {
      // The response body may be plain text rather than JSON.
    }
    return body.isBlank() ? "No error details were provided." : body;
  }
}
