package org.eclipse.cargotracker.interfaces;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CoordinatesTest {

  @Test
  void getters_withPositiveAndNegativeValues_returnConstructorValues() {
    Coordinates coordinates = new Coordinates(37.7749, -122.4194);

    assertEquals(37.7749, coordinates.getLatitude());
    assertEquals(-122.4194, coordinates.getLongitude());
  }

  @Test
  void getters_withZeroValues_returnZero() {
    Coordinates coordinates = new Coordinates(0, 0);

    assertEquals(0, coordinates.getLatitude());
    assertEquals(0, coordinates.getLongitude());
  }
}
