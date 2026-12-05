package org.eclipse.cargotracker.javafx.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RestCargoServiceTest {

  private HttpServer server;
  private RestCargoService service;

  @BeforeEach
  void setUp() throws IOException {
    server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.start();
    service =
        new RestCargoService(
            "http://localhost:" + server.getAddress().getPort() + "/cargo-tracker/rest/");
  }

  @AfterEach
  void tearDown() {
    server.stop(0);
  }

  @Test
  void listCargosMapsTheServerResponse() {
    server.createContext(
        "/cargo-tracker/rest/cargos",
        exchange -> {
          byte[] response =
              """
              [{"trackingId":"ABC123","originCode":"SESTO","finalDestinationCode":"FIHEL","arrivalDeadline":"2027-03-03"}]
              """
                  .getBytes(StandardCharsets.UTF_8);
          exchange.getResponseHeaders().add("Content-Type", "application/json");
          exchange.sendResponseHeaders(200, response.length);
          exchange.getResponseBody().write(response);
          exchange.close();
        });

    var cargos = service.listCargos();

    assertEquals(1, cargos.size());
    assertEquals("ABC123", cargos.get(0).trackingId());
    assertEquals("SESTO", cargos.get(0).origin());
    assertEquals("FIHEL", cargos.get(0).destination());
    assertEquals(LocalDate.of(2027, 3, 3), cargos.get(0).arrivalDeadline());
  }

  @Test
  void bookCargoPostsTheExpectedJsonAndReturnsTrackingId() {
    AtomicReference<String> requestBody = new AtomicReference<>();
    server.createContext(
        "/cargo-tracker/rest/cargos",
        exchange -> {
          requestBody.set(
              new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
          byte[] response = "{\"trackingId\":\"ABC123\"}".getBytes(StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(201, response.length);
          exchange.getResponseBody().write(response);
          exchange.close();
        });

    String trackingId = service.bookCargo("SESTO", "FIHEL", LocalDate.of(2027, 3, 3));

    assertEquals("ABC123", trackingId);
    assertEquals(
        "{\"origin\":\"SESTO\",\"destination\":\"FIHEL\",\"arrivalDeadline\":\"2027-03-03\"}",
        requestBody.get());
  }

  @Test
  void reportsServerErrors() {
    server.createContext(
        "/cargo-tracker/rest/cargos",
        exchange -> {
          byte[] response =
              "{\"message\":\"Invalid booking request.\"}".getBytes(StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(400, response.length);
          exchange.getResponseBody().write(response);
          exchange.close();
        });

    IllegalStateException error =
        assertThrows(
            IllegalStateException.class,
            () -> service.bookCargo("SESTO", "FIHEL", LocalDate.of(2027, 3, 3)));

    assertEquals(
        "Cargo Tracker API returned HTTP 400: Invalid booking request.", error.getMessage());
  }
}
