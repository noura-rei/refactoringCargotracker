package org.eclipse.cargotracker.infrastructure.messaging.jms;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.jms.Destination;
import java.lang.reflect.Field;
import org.eclipse.cargotracker.domain.model.cargo.Cargo;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.junit.jupiter.api.Test;

class JmsCargoEventsTest {

  @Test
  void cargoWasHandled_sendsTrackingIdToHandledQueue() throws Exception {
    JmsEventSender sender = mock(JmsEventSender.class);
    Destination queue = mock(Destination.class);
    Cargo cargo = mock(Cargo.class);
    TrackingId trackingId = new TrackingId("TRACK-1");
    HandlingEvent event = mock(HandlingEvent.class);
    when(event.getCargo()).thenReturn(cargo);
    when(cargo.getTrackingId()).thenReturn(trackingId);
    JmsCargoEvents events = events(sender);
    setField(events, "cargoHandledQueue", queue);

    events.cargoWasHandled(event);

    verify(sender).send(queue, "TRACK-1", "Cargo was handled {0}", 0);
  }

  @Test
  void cargoWasMisdirected_sendsTrackingIdToMisdirectedQueue() throws Exception {
    JmsEventSender sender = mock(JmsEventSender.class);
    Destination queue = mock(Destination.class);
    Cargo cargo = cargo("TRACK-2");
    JmsCargoEvents events = events(sender);
    setField(events, "misdirectedCargoQueue", queue);

    events.cargoWasMisdirected(cargo);

    verify(sender).send(queue, "TRACK-2", "Cargo was misdirected {0}", 0);
  }

  @Test
  void cargoHasArrived_sendsTrackingIdToDeliveredQueue() throws Exception {
    JmsEventSender sender = mock(JmsEventSender.class);
    Destination queue = mock(Destination.class);
    Cargo cargo = cargo("TRACK-3");
    JmsCargoEvents events = events(sender);
    setField(events, "deliveredCargoQueue", queue);

    events.cargoHasArrived(cargo);

    verify(sender).send(queue, "TRACK-3", "Cargo has arrived {0}", 0);
  }

  private static Cargo cargo(String id) {
    Cargo cargo = mock(Cargo.class);
    when(cargo.getTrackingId()).thenReturn(new TrackingId(id));
    return cargo;
  }

  private static JmsCargoEvents events(JmsEventSender sender) throws Exception {
    JmsCargoEvents events = new JmsCargoEvents();
    setField(events, "eventSender", sender);
    return events;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
