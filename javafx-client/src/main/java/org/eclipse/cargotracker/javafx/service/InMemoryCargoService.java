package org.eclipse.cargotracker.javafx.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.eclipse.cargotracker.javafx.model.CargoSummary;

/** Fake back end so the UI can be developed and demonstrated without the server running. */
public class InMemoryCargoService implements CargoService {

  private final List<CargoSummary> cargos = new ArrayList<>();

  @Override
  public synchronized String bookCargo(
      String originUnLocode, String destinationUnLocode, LocalDate arrivalDeadline) {
    // Same rules as the domain's RouteSpecification: the UI must not accept what the server refuses.
    if (originUnLocode == null || destinationUnLocode == null || arrivalDeadline == null) {
      throw new IllegalArgumentException("Origin, destination and deadline are required.");
    }
    if (originUnLocode.equals(destinationUnLocode)) {
      throw new IllegalArgumentException("Origin and destination must be different.");
    }
    String trackingId = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    cargos.add(new CargoSummary(trackingId, originUnLocode, destinationUnLocode, arrivalDeadline));
    return trackingId;
  }

  @Override
  public synchronized List<CargoSummary> listCargos() {
    return List.copyOf(cargos);
  }
}
