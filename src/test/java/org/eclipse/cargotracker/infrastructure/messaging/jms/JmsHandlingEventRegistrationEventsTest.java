package org.eclipse.cargotracker.infrastructure.messaging.jms;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import jakarta.jms.Destination;
import java.lang.reflect.Field;
import org.eclipse.cargotracker.application.HandlingEventRegistrationAttempt;
import org.junit.jupiter.api.Test;

class JmsHandlingEventRegistrationEventsTest {

  @Test
  void receivedAttempt_sendsToRegistrationQueueWithOneSecondTtl() throws Exception {
    JmsEventSender sender = mock(JmsEventSender.class);
    Destination queue = mock(Destination.class);
    HandlingEventRegistrationAttempt attempt = mock(HandlingEventRegistrationAttempt.class);
    JmsHandlingEventRegistrationEvents events = new JmsHandlingEventRegistrationEvents();
    setField(events, "eventSender", sender);
    setField(events, "handlingEventQueue", queue);

    events.receivedHandlingEventRegistrationAttempt(attempt);

    verify(sender).send(queue, attempt, "Received handling event registration attempt {0}", 1000);
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
