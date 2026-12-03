package org.eclipse.cargotracker.infrastructure.routing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.Leg;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.location.LocationRepository;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.cargotracker.domain.model.voyage.Voyage;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.eclipse.cargotracker.domain.model.voyage.VoyageRepository;
import org.eclipse.pathfinder.api.TransitEdge;
import org.eclipse.pathfinder.api.TransitPath;
import org.junit.jupiter.api.Test;

class TransitPathTranslatorTest {

  private static final LocalDateTime DEPARTURE = LocalDateTime.of(2026, 1, 2, 3, 4);
  private static final LocalDateTime ARRIVAL = LocalDateTime.of(2026, 1, 4, 5, 6);

  @Test
  void translate_withKnownVoyageAndLocations_buildsItinerary() throws Exception {
    LocationRepository locations = mock(LocationRepository.class);
    VoyageRepository voyages = mock(VoyageRepository.class);
    Location from = new Location(new UnLocode("USCHI"), "Chicago");
    Location to = new Location(new UnLocode("USDAL"), "Dallas");
    Voyage voyage = mock(Voyage.class);
    when(voyages.find(new VoyageNumber("V001"))).thenReturn(voyage);
    when(locations.find(new UnLocode("USCHI"))).thenReturn(from);
    when(locations.find(new UnLocode("USDAL"))).thenReturn(to);
    TransitPathTranslator translator = translator(locations, voyages);

    Itinerary itinerary = translator.translate(path());
    Leg leg = itinerary.getLegs().get(0);

    assertEquals(1, itinerary.getLegs().size());
    assertSame(voyage, leg.getVoyage());
    assertSame(from, leg.getLoadLocation());
    assertSame(to, leg.getUnloadLocation());
    assertEquals(DEPARTURE, leg.getLoadTime());
    assertEquals(ARRIVAL, leg.getUnloadTime());
    verify(voyages).find(new VoyageNumber("V001"));
    verify(locations).find(new UnLocode("USCHI"));
    verify(locations).find(new UnLocode("USDAL"));
  }

  @Test
  void translate_withUnknownVoyage_failsWithClearMessage() throws Exception {
    LocationRepository locations = mock(LocationRepository.class);
    VoyageRepository voyages = mock(VoyageRepository.class);
    when(voyages.find(new VoyageNumber("V001"))).thenReturn(null);

    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class, () -> translator(locations, voyages).translate(path()));

    assertEquals("Unknown voyage number: V001", exception.getMessage());
  }

  @Test
  void translate_withUnknownOrigin_failsWithClearMessage() throws Exception {
    LocationRepository locations = mock(LocationRepository.class);
    VoyageRepository voyages = mock(VoyageRepository.class);
    when(voyages.find(new VoyageNumber("V001"))).thenReturn(mock(Voyage.class));
    when(locations.find(new UnLocode("USCHI"))).thenReturn(null);

    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class, () -> translator(locations, voyages).translate(path()));

    assertEquals("Unknown location UN/LOCODE: USCHI", exception.getMessage());
  }

  @Test
  void translate_withUnknownDestination_failsWithClearMessage() throws Exception {
    LocationRepository locations = mock(LocationRepository.class);
    VoyageRepository voyages = mock(VoyageRepository.class);
    when(voyages.find(new VoyageNumber("V001"))).thenReturn(mock(Voyage.class));
    when(locations.find(new UnLocode("USCHI")))
        .thenReturn(new Location(new UnLocode("USCHI"), "Chicago"));
    when(locations.find(new UnLocode("USDAL"))).thenReturn(null);

    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class, () -> translator(locations, voyages).translate(path()));

    assertEquals("Unknown location UN/LOCODE: USDAL", exception.getMessage());
  }

  private static TransitPath path() {
    return new TransitPath(List.of(new TransitEdge("V001", "USCHI", "USDAL", DEPARTURE, ARRIVAL)));
  }

  private static TransitPathTranslator translator(
      LocationRepository locations, VoyageRepository voyages) throws Exception {
    TransitPathTranslator translator = new TransitPathTranslator();
    setField(translator, "locationRepository", locations);
    setField(translator, "voyageRepository", voyages);
    return translator;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
