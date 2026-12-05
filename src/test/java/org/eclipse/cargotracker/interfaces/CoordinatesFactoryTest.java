package org.eclipse.cargotracker.interfaces;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.location.SampleLocations;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CoordinatesFactoryTest {

  @ParameterizedTest
  @MethodSource("knownLocations")
  void find_withKnownLocation_returnsCoordinatesThroughEachOverload(
      Location location, double latitude, double longitude) {
    Coordinates byLocation = CoordinatesFactory.find(location);
    Coordinates byUnLocode = CoordinatesFactory.find(location.getUnLocode());
    Coordinates byCode = CoordinatesFactory.find(location.getUnLocode().getIdString());

    assertCoordinates(latitude, longitude, byLocation);
    assertCoordinates(latitude, longitude, byUnLocode);
    assertCoordinates(latitude, longitude, byCode);
  }

  @Test
  void find_withUnknownValidCode_returnsNull() {
    assertNull(CoordinatesFactory.find("ZZZZZ"));
    assertNull(CoordinatesFactory.find(new UnLocode("ZZZZZ")));
    assertNull(CoordinatesFactory.find(new Location(new UnLocode("ZZZZZ"), "Unknown")));
  }

  @Test
  void find_withNullLocation_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> CoordinatesFactory.find((Location) null));
  }

  @Test
  void find_withNullUnLocode_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> CoordinatesFactory.find((UnLocode) null));
  }

  @Test
  void find_withNullCode_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> CoordinatesFactory.find((String) null));
  }

  @Test
  void privateConstructor_canBeInvokedReflectively() throws Exception {
    Constructor<CoordinatesFactory> constructor = CoordinatesFactory.class.getDeclaredConstructor();
    constructor.setAccessible(true);

    assertNotNull(constructor.newInstance());
  }

  private static Stream<Arguments> knownLocations() {
    return Stream.of(
        Arguments.of(SampleLocations.HONGKONG, 22.0, 114.0),
        Arguments.of(SampleLocations.MELBOURNE, -38.0, 145.0),
        Arguments.of(SampleLocations.STOCKHOLM, 59.0, 18.0),
        Arguments.of(SampleLocations.HELSINKI, 60.0, 25.0),
        Arguments.of(SampleLocations.CHICAGO, 42.0, -88.0),
        Arguments.of(SampleLocations.TOKYO, 36.0, 140.0),
        Arguments.of(SampleLocations.HAMBURG, 54.0, 10.0),
        Arguments.of(SampleLocations.SHANGHAI, 31.0, 121.0),
        Arguments.of(SampleLocations.ROTTERDAM, 52.0, 5.0),
        Arguments.of(SampleLocations.GOTHENBURG, 58.0, 12.0),
        Arguments.of(SampleLocations.HANGZOU, 30.0, 120.0),
        Arguments.of(SampleLocations.NEWYORK, 41.0, -74.0),
        Arguments.of(SampleLocations.DALLAS, 33.0, -97.0),
        Arguments.of(Location.UNKNOWN, -90.0, 0.0));
  }

  private static void assertCoordinates(
      double expectedLatitude, double expectedLongitude, Coordinates coordinates) {
    assertNotNull(coordinates);
    assertEquals(expectedLatitude, coordinates.getLatitude());
    assertEquals(expectedLongitude, coordinates.getLongitude());
  }
}
