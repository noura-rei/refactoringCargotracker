package org.eclipse.cargotracker.javafx.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Observable state of the application. The view binds to this list, so it refreshes by itself when
 * a controller adds an element.
 */
public class CargoListModel {

  private final ObservableList<CargoSummary> cargos = FXCollections.observableArrayList();

  public ObservableList<CargoSummary> getCargos() {
    return cargos;
  }

  public void add(CargoSummary cargo) {
    cargos.add(cargo);
  }
}
