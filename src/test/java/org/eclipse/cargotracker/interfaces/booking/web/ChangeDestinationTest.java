package org.eclipse.cargotracker.interfaces.booking.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoBookingFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoQueryFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.Location;
import org.junit.jupiter.api.Test;
import org.primefaces.PrimeFaces;

class ChangeDestinationTest {

  @Test
  void load_withTrackingIdLoadsLocationsAndCargo() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    List<Location> locations =
        new ArrayList<>(
            List.of(
                new Location("AAA", "Alpha"),
                new Location("BBB", "Beta"),
                new Location("CCC", "Gamma")));
    CargoRoute cargo = mock(CargoRoute.class);
    when(facade.listShippingLocations()).thenReturn(locations);
    when(facade.loadCargoForRouting("TRACK-1")).thenReturn(cargo);
    ChangeDestination change = new ChangeDestination();
    setField(change, "cargoQueryFacade", facade);
    change.setTrackingId("TRACK-1");

    change.load();

    assertSame(locations, change.getLocations());
    assertSame(cargo, change.getCargo());
    assertEquals("TRACK-1", change.getTrackingId());
    verify(facade).listShippingLocations();
    verify(facade).loadCargoForRouting("TRACK-1");
  }

  @Test
  void getPotentialDestinations_removesOriginAndCurrentDestination() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    Location origin = new Location("AAA", "Alpha");
    Location current = new Location("BBB", "Beta");
    Location candidate = new Location("CCC", "Gamma");
    List<Location> locations = new ArrayList<>(List.of(origin, current, candidate));
    CargoRoute cargo = mock(CargoRoute.class);
    when(cargo.getOriginCode()).thenReturn("aaa");
    when(cargo.getFinalDestinationCode()).thenReturn("BBB");
    when(facade.listShippingLocations()).thenReturn(locations);
    when(facade.loadCargoForRouting("TRACK-1")).thenReturn(cargo);
    ChangeDestination change = new ChangeDestination();
    setField(change, "cargoQueryFacade", facade);
    change.setTrackingId("TRACK-1");
    change.load();

    List<Location> result = change.getPotentialDestinations();

    assertSame(locations, result);
    assertEquals(List.of(candidate), result);
    assertEquals(List.of(candidate), change.getLocations());
  }

  @Test
  void getPotentialDestinations_withNoLocations_returnsEmptyList() throws Exception {
    CargoRoute cargo = mock(CargoRoute.class);
    when(cargo.getOriginCode()).thenReturn("AAA");
    when(cargo.getFinalDestinationCode()).thenReturn("BBB");
    ChangeDestination change = new ChangeDestination();
    setField(change, "locations", new ArrayList<>());
    setField(change, "cargo", cargo);

    assertEquals(List.of(), change.getPotentialDestinations());
  }

  @Test
  void changeDestination_withDestination_callsFacadeAndClosesDialog() throws Exception {
    CargoBookingFacade facade = mock(CargoBookingFacade.class);
    ChangeDestination change = new ChangeDestination();
    setField(change, "cargoBookingFacade", facade);
    change.setTrackingId("TRACK-1");
    change.setDestinationUnlocode("CCC");
    PrimeFaces primeFaces = mock(PrimeFaces.class);
    PrimeFaces.Dialog dialog = mock(PrimeFaces.Dialog.class);
    when(primeFaces.dialog()).thenReturn(dialog);

    try (var primeFacesMock = mockStatic(PrimeFaces.class)) {
      primeFacesMock.when(PrimeFaces::current).thenReturn(primeFaces);

      change.changeDestination();

      assertEquals("CCC", change.getDestinationUnlocode());
      verify(facade).changeDestination("TRACK-1", "CCC");
      verify(dialog).closeDynamic("DONE");
    }
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
