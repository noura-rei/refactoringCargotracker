package org.eclipse.cargotracker.interfaces.booking.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoQueryFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;
import org.junit.jupiter.api.Test;

class CargoDetailsTest {

  @Test
  void load_withTrackingId_loadsCargoAndExposesProperties() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    CargoRoute cargo = mock(CargoRoute.class);
    when(facade.loadCargoForRouting("TRACK-1")).thenReturn(cargo);
    CargoDetails details = new CargoDetails();
    setField(details, "cargoQueryFacade", facade);

    details.setTrackingId("TRACK-1");
    details.load();

    assertEquals("TRACK-1", details.getTrackingId());
    assertSame(cargo, details.getCargo());
    verify(facade).loadCargoForRouting("TRACK-1");
  }

  @Test
  void load_withNullTrackingId_passesNullToFacade() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    CargoRoute cargo = mock(CargoRoute.class);
    when(facade.loadCargoForRouting(null)).thenReturn(cargo);
    CargoDetails details = new CargoDetails();
    setField(details, "cargoQueryFacade", facade);

    details.setTrackingId(null);
    details.load();

    assertSame(cargo, details.getCargo());
    verify(facade).loadCargoForRouting(null);
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
