package org.eclipse.cargotracker.infrastructure.messaging.jms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.ObjectMessage;
import java.time.LocalDateTime;
import org.eclipse.cargotracker.application.HandlingEventRegistrationAttempt;
import org.eclipse.cargotracker.application.HandlingEventService;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.handling.CannotCreateHandlingEventException;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.junit.jupiter.api.Test;

class HandlingEventRegistrationAttemptConsumerTest {

  @Test
  void onMessage_withObjectMessage_registersAttempt() throws Exception {
    HandlingEventService service = mock(HandlingEventService.class);
    ObjectMessage message = mock(ObjectMessage.class);
    LocalDateTime completionTime = LocalDateTime.of(2026, 1, 2, 3, 4);
    TrackingId trackingId = new TrackingId("TRACK-1");
    VoyageNumber voyageNumber = new VoyageNumber("V001");
    UnLocode unLocode = new UnLocode("USCHI");
    HandlingEventRegistrationAttempt attempt =
        new HandlingEventRegistrationAttempt(
            LocalDateTime.now(),
            completionTime,
            trackingId,
            voyageNumber,
            HandlingEvent.Type.LOAD,
            unLocode);
    when(message.getObject()).thenReturn(attempt);
    HandlingEventRegistrationAttemptConsumer consumer =
        new HandlingEventRegistrationAttemptConsumer();
    setService(consumer, service);

    consumer.onMessage(message);

    verify(service)
        .registerHandlingEvent(
            completionTime, trackingId, voyageNumber, unLocode, HandlingEvent.Type.LOAD);
  }

  @Test
  void onMessage_withUnexpectedType_throwsClearIllegalArgumentException() throws Exception {
    HandlingEventRegistrationAttemptConsumer consumer =
        new HandlingEventRegistrationAttemptConsumer();
    setService(consumer, mock(HandlingEventService.class));

    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> consumer.onMessage(mock(Message.class)));

    assertEquals(
        "Expected an ObjectMessage containing a handling event registration attempt.",
        exception.getMessage());
  }

  @Test
  void onMessage_whenObjectCannotBeRead_rethrowsAccordingToDeadLetterPolicy() throws Exception {
    HandlingEventService service = mock(HandlingEventService.class);
    ObjectMessage message = mock(ObjectMessage.class);
    JMSException cause = new JMSException("unreadable");
    when(message.getObject()).thenThrow(cause);
    HandlingEventRegistrationAttemptConsumer consumer =
        new HandlingEventRegistrationAttemptConsumer();
    setService(consumer, service);

    RuntimeException exception =
        assertThrows(RuntimeException.class, () -> consumer.onMessage(message));

    assertEquals("Error occurred processing message", exception.getMessage());
    org.junit.jupiter.api.Assertions.assertSame(cause, exception.getCause());
  }

  @Test
  void onMessage_whenRegistrationFails_rethrowsAccordingToDeadLetterPolicy() throws Exception {
    HandlingEventService service = mock(HandlingEventService.class);
    ObjectMessage message = mock(ObjectMessage.class);
    CannotCreateHandlingEventException cause = new CannotCreateHandlingEventException();
    when(message.getObject())
        .thenReturn(
            new HandlingEventRegistrationAttempt(
                LocalDateTime.now(),
                LocalDateTime.now(),
                new TrackingId("TRACK-1"),
                null,
                HandlingEvent.Type.RECEIVE,
                new UnLocode("USCHI")));
    org.mockito.Mockito.doThrow(cause)
        .when(service)
        .registerHandlingEvent(
            org.mockito.ArgumentMatchers.any(LocalDateTime.class),
            org.mockito.ArgumentMatchers.any(TrackingId.class),
            org.mockito.ArgumentMatchers.isNull(),
            org.mockito.ArgumentMatchers.any(UnLocode.class),
            org.mockito.ArgumentMatchers.eq(HandlingEvent.Type.RECEIVE));
    HandlingEventRegistrationAttemptConsumer consumer =
        new HandlingEventRegistrationAttemptConsumer();
    setService(consumer, service);

    RuntimeException exception =
        assertThrows(RuntimeException.class, () -> consumer.onMessage(message));

    assertEquals("Error occurred processing message", exception.getMessage());
    org.junit.jupiter.api.Assertions.assertSame(cause, exception.getCause());
  }

  private static void setService(HandlingEventRegistrationAttemptConsumer consumer, Object service)
      throws Exception {
    java.lang.reflect.Field field =
        HandlingEventRegistrationAttemptConsumer.class.getDeclaredField("handlingEventService");
    field.setAccessible(true);
    field.set(consumer, service);
  }
}
