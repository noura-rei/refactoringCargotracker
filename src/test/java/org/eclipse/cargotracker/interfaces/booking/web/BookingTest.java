package org.eclipse.cargotracker.interfaces.booking.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIViewRoot;
import jakarta.faces.context.FacesContext;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoBookingFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoQueryFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.Location;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.primefaces.PrimeFaces;

class BookingTest {

  private static final List<Location> LOCATIONS =
      List.of(
          new Location("AAA", "Alpha"), new Location("BBB", "Beta"), new Location("CCC", "Gamma"));

  @Test
  void init_withLocations_setsTodayAndLoadsLocations() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    FacesContext context = facesContext("/admin/origin.xhtml");
    when(facade.listShippingLocations()).thenReturn(LOCATIONS);

    Booking booking = newBooking(facade, context);

    assertNotNull(booking.getToday());
    assertEquals(LocalDate.now(), booking.getToday());
    assertEquals(LOCATIONS, booking.getLocations());
    verify(facade).listShippingLocations();
  }

  @Test
  void getLocations_onDestinationView_excludesOriginIgnoringCase() throws Exception {
    Booking booking =
        newBooking(mock(CargoQueryFacade.class), facesContext("/admin/destination.xhtml"));
    booking.setOriginUnlocode("aaa");

    assertEquals(List.of(LOCATIONS.get(1), LOCATIONS.get(2)), booking.getLocations());
  }

  @Test
  void getLocations_onOriginViewWithDestination_excludesDestinationIgnoringCase() throws Exception {
    Booking booking = newBooking(mock(CargoQueryFacade.class), facesContext("/admin/origin.xhtml"));
    booking.setDestinationUnlocode("bBb");

    assertEquals(List.of(LOCATIONS.get(0), LOCATIONS.get(2)), booking.getLocations());
  }

  @Test
  void getLocations_onOriginViewWithoutDestination_keepsEveryLocation() throws Exception {
    Booking booking = newBooking(mock(CargoQueryFacade.class), facesContext("/admin/origin.xhtml"));

    assertEquals(LOCATIONS, booking.getLocations());
  }

  @Test
  void getLocations_withNoShippingLocations_returnsEmptyList() throws Exception {
    Booking booking =
        newBooking(mock(CargoQueryFacade.class), facesContext("/admin/origin.xhtml"), List.of());

    assertEquals(List.of(), booking.getLocations());
  }

  @Test
  void setOriginUnlocode_withKnownCode_setsCodeAndNameCaseInsensitively() throws Exception {
    Booking booking = newBooking(mock(CargoQueryFacade.class), facesContext("/admin/origin.xhtml"));

    booking.setOriginUnlocode("aAa");

    assertEquals("aAa", booking.getOriginUnlocode());
    assertEquals("Alpha", booking.getOriginName());
  }

  @Test
  void setOriginUnlocode_withUnknownCode_throwsIllegalArgumentException() throws Exception {
    Booking booking = newBooking(mock(CargoQueryFacade.class), facesContext("/admin/origin.xhtml"));

    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> booking.setOriginUnlocode("ZZZ"));

    assertEquals("Unknown origin UN/LOCODE: ZZZ", exception.getMessage());
  }

  @Test
  void setDestinationUnlocode_withKnownCode_setsCodeAndNameCaseInsensitively() throws Exception {
    Booking booking = newBooking(mock(CargoQueryFacade.class), facesContext("/admin/origin.xhtml"));

    booking.setDestinationUnlocode("bBb");

    assertEquals("bBb", booking.getDestinationUnlocode());
    assertEquals("Beta", booking.getDestinationName());
  }

  @Test
  void setDestinationUnlocode_withUnknownCode_throwsIllegalArgumentException() throws Exception {
    Booking booking = newBooking(mock(CargoQueryFacade.class), facesContext("/admin/origin.xhtml"));

    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> booking.setDestinationUnlocode("ZZZ"));

    assertEquals("Unknown destination UN/LOCODE: ZZZ", exception.getMessage());
  }

  @Test
  void deadlineUpdated_withOneDayOrMore_enablesBookingAndUpdatesAjaxTargets() throws Exception {
    Booking booking = newBooking(mock(CargoQueryFacade.class), facesContext("/admin/origin.xhtml"));
    PrimeFaces primeFaces = mock(PrimeFaces.class);
    PrimeFaces.Ajax ajax = mock(PrimeFaces.Ajax.class);
    when(primeFaces.ajax()).thenReturn(ajax);

    try (var primeFacesMock = mockStatic(PrimeFaces.class)) {
      primeFacesMock.when(PrimeFaces::current).thenReturn(primeFaces);
      booking.setArrivalDeadline(booking.getToday().plusDays(1));

      booking.deadlineUpdated();

      assertEquals(1, booking.getDuration());
      assertTrue(booking.isBookable());
      verify(ajax).update("dateForm:durationPanel");
      verify(ajax).update("dateForm:bookBtn");
    }
  }

  @ParameterizedTest
  @ValueSource(longs = {0, -1})
  void deadlineUpdated_withLessThanOneDay_disablesBooking(long days) throws Exception {
    Booking booking = newBooking(mock(CargoQueryFacade.class), facesContext("/admin/origin.xhtml"));
    PrimeFaces primeFaces = mock(PrimeFaces.class);
    when(primeFaces.ajax()).thenReturn(mock(PrimeFaces.Ajax.class));

    try (var primeFacesMock = mockStatic(PrimeFaces.class)) {
      primeFacesMock.when(PrimeFaces::current).thenReturn(primeFaces);
      booking.setArrivalDeadline(booking.getToday().plusDays(days));

      booking.deadlineUpdated();

      assertEquals(days, booking.getDuration());
      assertFalse(booking.isBookable());
    }
  }

  @Test
  void register_withDifferentLocations_booksCargoAndReturnsDashboard() throws Exception {
    CargoQueryFacade queryFacade = mock(CargoQueryFacade.class);
    CargoBookingFacade bookingFacade = mock(CargoBookingFacade.class);
    Booking booking = newBooking(queryFacade, bookingFacade, facesContext("/admin/origin.xhtml"));
    LocalDate deadline = LocalDate.now().plusDays(3);
    booking.setOriginUnlocode("AAA");
    booking.setDestinationUnlocode("BBB");
    booking.setArrivalDeadline(deadline);

    String result = booking.register();

    assertEquals("/admin/dashboard.xhtml", result);
    assertEquals(deadline, booking.getArrivalDeadline());
    verify(bookingFacade).bookNewCargo("AAA", "BBB", deadline);
  }

  @Test
  void register_withSameLocation_addsErrorMessageAndDoesNotBook() throws Exception {
    CargoQueryFacade queryFacade = mock(CargoQueryFacade.class);
    CargoBookingFacade bookingFacade = mock(CargoBookingFacade.class);
    FacesContext context = facesContext("/admin/origin.xhtml");
    Booking booking = newBooking(queryFacade, bookingFacade, context);
    booking.setOriginUnlocode("AAA");
    booking.setDestinationUnlocode("AAA");

    String result = booking.register();

    assertNull(result);
    var messageCaptor = org.mockito.ArgumentCaptor.forClass(FacesMessage.class);
    verify(context).addMessage(isNull(), messageCaptor.capture());
    assertEquals(
        "Origin and destination cannot be the same.", messageCaptor.getValue().getSummary());
    assertEquals(FacesMessage.SEVERITY_ERROR, messageCaptor.getValue().getSeverity());
    org.mockito.Mockito.verifyNoInteractions(bookingFacade);
  }

  @Test
  void getReturnValue_returnsDashboardOutcome() {
    Booking booking = new Booking();

    assertEquals("/admin/dashboard.xhtml", booking.getReturnValue());
  }

  private static Booking newBooking(CargoQueryFacade facade, FacesContext context)
      throws Exception {
    return newBooking(facade, context, LOCATIONS);
  }

  private static Booking newBooking(
      CargoQueryFacade facade, FacesContext context, List<Location> locations) throws Exception {
    return newBooking(facade, mock(CargoBookingFacade.class), context, locations);
  }

  private static Booking newBooking(
      CargoQueryFacade queryFacade, CargoBookingFacade bookingFacade, FacesContext context)
      throws Exception {
    return newBooking(queryFacade, bookingFacade, context, LOCATIONS);
  }

  private static Booking newBooking(
      CargoQueryFacade queryFacade,
      CargoBookingFacade bookingFacade,
      FacesContext context,
      List<Location> locations)
      throws Exception {
    when(queryFacade.listShippingLocations()).thenReturn(locations);
    Booking booking = new Booking();
    setField(booking, "cargoQueryFacade", queryFacade);
    setField(booking, "cargoBookingFacade", bookingFacade);
    setField(booking, "context", context);
    booking.init();
    return booking;
  }

  private static FacesContext facesContext(String viewId) {
    FacesContext context = mock(FacesContext.class);
    UIViewRoot viewRoot = mock(UIViewRoot.class);
    when(context.getViewRoot()).thenReturn(viewRoot);
    when(viewRoot.getViewId()).thenReturn(viewId);
    return context;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
