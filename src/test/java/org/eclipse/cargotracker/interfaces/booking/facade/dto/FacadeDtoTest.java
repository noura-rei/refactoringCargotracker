package org.eclipse.cargotracker.interfaces.booking.facade.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Serializable;
import java.util.List;
import org.junit.jupiter.api.Test;

class FacadeDtoTest {

  @Test
  void cargoRoute_withFormattedDeadlineKeepsStringAndExposesRouteProperties() {
    Location origin = new Location("USCHI", "Chicago");
    Location destination = new Location("SESTO", "Stockholm");
    Location lastKnown = new Location("USCHI", "Chicago");
    Leg leg = new Leg("V100", origin, destination, "12/3/2026 10:30 AM", "12/4/2026 11:45 AM");
    CargoRoute route =
        new CargoRoute(
            "TRACK-1",
            origin,
            destination,
            "12/3/2026",
            false,
            false,
            lastKnown,
            "NOT_RECEIVED",
            List.of(leg));

    assertEquals("TRACK-1", route.getTrackingId());
    assertEquals("12/3/2026", route.getArrivalDeadline());
    assertEquals("Chicago (USCHI)", route.getOrigin());
    assertEquals("Stockholm (SESTO)", route.getFinalDestination());
    assertEquals("Chicago (USCHI)", route.getLastKnownLocation());
    assertTrue(route.isRouted());
    assertFalse(route.isClaimed());
    assertFalse(route.isMisrouted());
    assertEquals("NOT_RECEIVED", route.getTransportStatus());
    assertEquals(List.of(leg), route.getLegs());
  }

  @Test
  void leg_withFormattedTimesKeepsStringsAndExposesLocations() {
    Location from = new Location("USCHI", "Chicago");
    Location to = new Location("SESTO", "Stockholm");
    Leg leg = new Leg("V100", from, to, "12/3/2026 10:30 AM", "12/4/2026 11:45 AM");

    assertEquals("V100", leg.getVoyageNumber());
    assertEquals("USCHI", leg.getFromUnLocode());
    assertEquals("Chicago", leg.getFromName());
    assertEquals("SESTO", leg.getToUnLocode());
    assertEquals("Stockholm", leg.getToName());
    assertEquals("12/3/2026 10:30 AM", leg.getLoadTime());
    assertEquals("12/4/2026 11:45 AM", leg.getUnloadTime());
    assertTrue(leg.toString().contains("voyageNumber=V100"));
  }

  @Test
  void trackingDtos_implementSerializable() {
    CargoStatus status =
        new CargoStatus("TRACK-1", "Stockholm", "In port", false, "?", "", List.of());
    TrackingEvents event = new TrackingEvents(true, "Received in Chicago", "12/3/2026 10:30 AM");

    assertTrue(status instanceof Serializable);
    assertTrue(event instanceof Serializable);
    assertEquals("TRACK-1", status.getTrackingId());
    assertEquals("Received in Chicago", event.getDescription());
    assertTrue(event.isExpected());
  }
}
