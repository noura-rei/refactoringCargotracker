package org.eclipse.cargotracker.interfaces.booking.facade.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDate;
import org.eclipse.cargotracker.application.BookingService;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.junit.jupiter.api.Test;

class DefaultCargoBookingFacadeTest {

  @Test
  void bookNewCargo_withCodesReturnsTrackingId() throws Exception {
    BookingService bookingService = mock(BookingService.class);
    TrackingId trackingId = new TrackingId("TRACK-1");
    when(bookingService.bookNewCargo(
            org.mockito.ArgumentMatchers.any(),
            org.mockito.ArgumentMatchers.any(),
            org.mockito.ArgumentMatchers.any()))
        .thenReturn(trackingId);
    DefaultCargoBookingFacade facade = new DefaultCargoBookingFacade();
    setField(facade, "bookingService", bookingService);
    LocalDate deadline = LocalDate.of(2027, 1, 15);

    String result = facade.bookNewCargo("USCHI", "SESTO", deadline);

    assertEquals("TRACK-1", result);
    verify(bookingService)
        .bookNewCargo(
            new org.eclipse.cargotracker.domain.model.location.UnLocode("USCHI"),
            new org.eclipse.cargotracker.domain.model.location.UnLocode("SESTO"),
            deadline);
  }

  @Test
  void changeDestination_withTrackingAndDestinationDelegates() throws Exception {
    BookingService bookingService = mock(BookingService.class);
    DefaultCargoBookingFacade facade = new DefaultCargoBookingFacade();
    setField(facade, "bookingService", bookingService);

    facade.changeDestination("TRACK-1", "USDAL");

    verify(bookingService)
        .changeDestination(
            new TrackingId("TRACK-1"),
            new org.eclipse.cargotracker.domain.model.location.UnLocode("USDAL"));
  }

  @Test
  void changeDeadline_withTrackingIdDelegates() throws Exception {
    BookingService bookingService = mock(BookingService.class);
    DefaultCargoBookingFacade facade = new DefaultCargoBookingFacade();
    setField(facade, "bookingService", bookingService);
    LocalDate deadline = LocalDate.of(2027, 1, 15);

    facade.changeDeadline("TRACK-1", deadline);

    verify(bookingService).changeDeadline(new TrackingId("TRACK-1"), deadline);
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
