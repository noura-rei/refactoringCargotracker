package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import org.eclipse.cargotracker.application.util.DateConverter;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.location.LocationRepository;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.cargotracker.domain.model.voyage.Voyage;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.eclipse.cargotracker.domain.model.voyage.VoyageRepository;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.RouteCandidate;
import org.junit.jupiter.api.Test;

class ItineraryFactoryTest {

  private static final String LOAD_TIME = "12/3/2026 10:30 AM";
  private static final String UNLOAD_TIME = "12/4/2026 11:45 AM";

  @Test
  void fromDTO_withValidLegBuildsDomainItinerary() throws Exception {
    LocationRepository locationRepository = mock(LocationRepository.class);
    VoyageRepository voyageRepository = mock(VoyageRepository.class);
    Location origin = mock(Location.class);
    Location destination = mock(Location.class);
    Voyage voyage = mock(Voyage.class);
    when(locationRepository.find(new UnLocode("USCHI"))).thenReturn(origin);
    when(locationRepository.find(new UnLocode("SESTO"))).thenReturn(destination);
    when(voyageRepository.find(new VoyageNumber("V100"))).thenReturn(voyage);
    ItineraryFactory factory = factory(locationRepository, voyageRepository);
    RouteCandidate candidate =
        new RouteCandidate(
            List.of(
                new org.eclipse.cargotracker.interfaces.booking.facade.dto.Leg(
                    "V100",
                    new org.eclipse.cargotracker.interfaces.booking.facade.dto.Location(
                        "USCHI", "Chicago"),
                    new org.eclipse.cargotracker.interfaces.booking.facade.dto.Location(
                        "SESTO", "Stockholm"),
                    LOAD_TIME,
                    UNLOAD_TIME)));

    Itinerary result = factory.fromDTO(candidate);

    assertEquals(1, result.getLegs().size());
    assertEquals(DateConverter.toDateTime(LOAD_TIME), result.getLegs().get(0).getLoadTime());
    assertEquals(DateConverter.toDateTime(UNLOAD_TIME), result.getLegs().get(0).getUnloadTime());
  }

  @Test
  void fromDTO_withUnknownVoyageFailsClearly() throws Exception {
    LocationRepository locationRepository = mock(LocationRepository.class);
    VoyageRepository voyageRepository = mock(VoyageRepository.class);
    when(voyageRepository.find(new VoyageNumber("V404"))).thenReturn(null);
    ItineraryFactory factory = factory(locationRepository, voyageRepository);

    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> factory.fromDTO(candidate("V404")));

    assertEquals("Unknown voyage number: V404", exception.getMessage());
  }

  @Test
  void fromDTO_withUnknownOriginFailsClearly() throws Exception {
    LocationRepository locationRepository = mock(LocationRepository.class);
    VoyageRepository voyageRepository = mock(VoyageRepository.class);
    when(voyageRepository.find(new VoyageNumber("V100"))).thenReturn(mock(Voyage.class));
    when(locationRepository.find(new UnLocode("USCHI"))).thenReturn(null);
    ItineraryFactory factory = factory(locationRepository, voyageRepository);

    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> factory.fromDTO(candidate("V100")));

    assertEquals("Unknown location UN/LOCODE: USCHI", exception.getMessage());
  }

  private static RouteCandidate candidate(String voyageNumber) {
    return new RouteCandidate(
        List.of(
            new org.eclipse.cargotracker.interfaces.booking.facade.dto.Leg(
                voyageNumber,
                new org.eclipse.cargotracker.interfaces.booking.facade.dto.Location(
                    "USCHI", "Chicago"),
                new org.eclipse.cargotracker.interfaces.booking.facade.dto.Location(
                    "SESTO", "Stockholm"),
                LOAD_TIME,
                UNLOAD_TIME)));
  }

  private static ItineraryFactory factory(
      LocationRepository locationRepository, VoyageRepository voyageRepository) throws Exception {
    ItineraryFactory factory = new ItineraryFactory();
    setField(factory, "locationRepository", locationRepository);
    setField(factory, "voyageRepository", voyageRepository);
    return factory;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
