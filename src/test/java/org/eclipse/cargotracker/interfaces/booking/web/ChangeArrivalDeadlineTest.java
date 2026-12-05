package org.eclipse.cargotracker.interfaces.booking.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDate;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoBookingFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoQueryFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;
import org.junit.jupiter.api.Test;
import org.primefaces.PrimeFaces;

class ChangeArrivalDeadlineTest {

  @Test
  void load_withCargoDeadline_loadsCargoAndConvertsDeadline() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    CargoRoute cargo = mock(CargoRoute.class);
    when(facade.loadCargoForRouting("TRACK-1")).thenReturn(cargo);
    when(cargo.getArrivalDeadline()).thenReturn("12/3/2026");
    ChangeArrivalDeadline change = new ChangeArrivalDeadline();
    setField(change, "cargoQueryFacade", facade);
    change.setTrackingId("TRACK-1");

    change.load();

    assertSame(cargo, change.getCargo());
    assertEquals("TRACK-1", change.getTrackingId());
    assertEquals(LocalDate.of(2026, 12, 3), change.getArrivalDeadline());
    verify(facade).loadCargoForRouting("TRACK-1");
  }

  @Test
  void setArrivalDeadline_withDate_exposesDate() {
    ChangeArrivalDeadline change = new ChangeArrivalDeadline();
    LocalDate deadline = LocalDate.of(2027, 1, 15);

    change.setArrivalDeadline(deadline);

    assertEquals(deadline, change.getArrivalDeadline());
  }

  @Test
  void changeArrivalDeadline_withDate_callsFacadeAndClosesDialog() throws Exception {
    CargoBookingFacade facade = mock(CargoBookingFacade.class);
    ChangeArrivalDeadline change = new ChangeArrivalDeadline();
    setField(change, "cargoBookingFacade", facade);
    change.setTrackingId("TRACK-1");
    LocalDate deadline = LocalDate.of(2027, 1, 15);
    change.setArrivalDeadline(deadline);
    PrimeFaces primeFaces = mock(PrimeFaces.class);
    PrimeFaces.Dialog dialog = mock(PrimeFaces.Dialog.class);
    when(primeFaces.dialog()).thenReturn(dialog);

    try (var primeFacesMock = mockStatic(PrimeFaces.class)) {
      primeFacesMock.when(PrimeFaces::current).thenReturn(primeFaces);

      change.changeArrivalDeadline();

      verify(facade).changeDeadline("TRACK-1", deadline);
      verify(dialog).closeDynamic("DONE");
    }
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
