package org.eclipse.cargotracker.javafx.service;

import java.time.LocalDate;
import java.util.List;
import org.eclipse.cargotracker.javafx.model.CargoSummary;

/**
 * What the UI needs from the back end. Controllers depend on this interface only (Dependency
 * Inversion), so the in-memory version can be replaced by the REST version without touching them.
 */
public interface CargoService {

  /** Books a cargo and returns its tracking ID. */
  String bookCargo(String originUnLocode, String destinationUnLocode, LocalDate arrivalDeadline);

  List<CargoSummary> listCargos();
}
