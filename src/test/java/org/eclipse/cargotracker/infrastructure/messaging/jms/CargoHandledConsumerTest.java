package org.eclipse.cargotracker.infrastructure.messaging.jms;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import java.lang.reflect.Field;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.eclipse.cargotracker.application.CargoInspectionService;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.junit.jupiter.api.Test;

class CargoHandledConsumerTest {

  @Test
  void onMessage_withTextMessage_inspectsCargo() throws Exception {
    CargoInspectionService inspectionService = mock(CargoInspectionService.class);
    TextMessage message = mock(TextMessage.class);
    when(message.getText()).thenReturn("TRACK-1");
    CargoHandledConsumer consumer = new CargoHandledConsumer();
    setField(consumer, "cargoInspectionService", inspectionService);
    setField(consumer, "logger", mock(Logger.class));

    consumer.onMessage(message);

    verify(inspectionService).inspectCargo(new TrackingId("TRACK-1"));
  }

  @Test
  void onMessage_withUnexpectedType_throwsClearIllegalArgumentException() throws Exception {
    CargoHandledConsumer consumer = new CargoHandledConsumer();
    setField(consumer, "cargoInspectionService", mock(CargoInspectionService.class));
    setField(consumer, "logger", mock(Logger.class));

    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> consumer.onMessage(mock(Message.class)));

    org.junit.jupiter.api.Assertions.assertEquals(
        "Expected a TextMessage containing a tracking ID.", exception.getMessage());
  }

  @Test
  void onMessage_whenTextCannotBeRead_logsExistingSevereMessage() throws Exception {
    Logger logger = mock(Logger.class);
    TextMessage message = mock(TextMessage.class);
    JMSException exception = new JMSException("unreadable");
    when(message.getText()).thenThrow(exception);
    CargoHandledConsumer consumer = new CargoHandledConsumer();
    setField(consumer, "cargoInspectionService", mock(CargoInspectionService.class));
    setField(consumer, "logger", logger);

    consumer.onMessage(message);

    verify(logger).log(Level.SEVERE, "Error procesing JMS message", exception);
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
