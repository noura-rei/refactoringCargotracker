package org.eclipse.cargotracker.interfaces.booking.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoQueryFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoStatus;
import org.junit.jupiter.api.Test;

class TrackTest {

  @Test
  void init_withTrackingIds_loadsIdsAndQueryGetterReturnsThem() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    List<String> trackingIds = List.of("TRACK-1", "TRACK-2");
    when(facade.listAllTrackingIds()).thenReturn(trackingIds);
    Track track = new Track();
    setField(track, "cargoQueryFacade", facade);

    track.init();

    assertSame(trackingIds, track.getTrackingIds("ignored query"));
    verify(facade).listAllTrackingIds();
  }

  @Test
  void init_withNoTrackingIds_exposesEmptyList() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    when(facade.listAllTrackingIds()).thenReturn(List.of());
    Track track = new Track();
    setField(track, "cargoQueryFacade", facade);

    track.init();

    assertEquals(List.of(), track.getTrackingIds(null));
  }

  @Test
  void onTrackById_withTrackingIdLoadsCargoAndExposesProperties() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    CargoStatus cargo = mock(CargoStatus.class);
    when(facade.loadCargoForTracking("TRACK-1")).thenReturn(cargo);
    Track track = new Track();
    setField(track, "cargoQueryFacade", facade);

    track.setTrackingId("TRACK-1");
    track.onTrackById();

    assertEquals("TRACK-1", track.getTrackingId());
    assertSame(cargo, track.getCargo());
    verify(facade).loadCargoForTracking("TRACK-1");
  }

  @Test
  void onTrackById_withNullTrackingIdPassesNullToFacade() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    when(facade.loadCargoForTracking(null)).thenReturn(null);
    Track track = new Track();
    setField(track, "cargoQueryFacade", facade);

    track.setTrackingId(null);
    track.onTrackById();

    assertNull(track.getCargo());
    verify(facade).loadCargoForTracking(null);
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
