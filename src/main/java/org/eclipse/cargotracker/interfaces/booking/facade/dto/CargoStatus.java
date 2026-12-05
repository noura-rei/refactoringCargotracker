package org.eclipse.cargotracker.interfaces.booking.facade.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CargoStatus implements Serializable {

  private static final long serialVersionUID = 1L;

  private final String trackingId;
  private final String destination;
  private final String statusText;
  private final boolean misdirected;
  private final String eta;
  private final String nextExpectedActivity;
  private final List<TrackingEvents> events;

  public CargoStatus(
      String trackingId,
      String destination,
      String statusText,
      boolean misdirected,
      String eta,
      String nextExpectedActivity,
      List<TrackingEvents> handlingEvents) {
    this.trackingId = trackingId;
    this.destination = destination;
    this.statusText = statusText;
    this.misdirected = misdirected;
    this.eta = eta;
    this.nextExpectedActivity = nextExpectedActivity;
    this.events = new ArrayList<>(handlingEvents.size());

    events.addAll(handlingEvents);
  }

  public String getTrackingId() {
    return trackingId;
  }

  public String getDestination() {
    return destination;
  }

  /**
   * @return A readable string describing the cargo status.
   */
  public String getStatusText() {
    return statusText;
  }

  public boolean isMisdirected() {
    return misdirected;
  }

  public String getEta() {
    return eta;
  }

  public String getNextExpectedActivity() {
    return nextExpectedActivity;
  }

  public List<TrackingEvents> getEvents() {
    return List.copyOf(events);
  }
}
