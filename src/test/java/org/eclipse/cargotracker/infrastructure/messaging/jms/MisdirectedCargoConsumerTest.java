package org.eclipse.cargotracker.infrastructure.messaging.jms;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import java.lang.reflect.Field;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class MisdirectedCargoConsumerTest {

  @Test
  void onMessage_withStringBody_logsMisdirectedMessage() throws Exception {
    Logger logger = mock(Logger.class);
    Message message = mock(Message.class);
    when(message.getBody(String.class)).thenReturn("TRACK-2");
    MisdirectedCargoConsumer consumer = new MisdirectedCargoConsumer();
    setLogger(consumer, logger);

    consumer.onMessage(message);

    verify(logger).log(Level.INFO, "Cargo with tracking ID {0} misdirected.", "TRACK-2");
  }

  @Test
  void onMessage_whenBodyReadFails_logsWarning() throws Exception {
    Logger logger = mock(Logger.class);
    Message message = mock(Message.class);
    JMSException exception = new JMSException("unreadable");
    when(message.getBody(String.class)).thenThrow(exception);
    MisdirectedCargoConsumer consumer = new MisdirectedCargoConsumer();
    setLogger(consumer, logger);

    consumer.onMessage(message);

    verify(logger).log(Level.WARNING, "Error processing message.", exception);
  }

  private static void setLogger(Object target, Logger logger) throws Exception {
    Field field = AbstractCargoMessageConsumer.class.getDeclaredField("logger");
    field.setAccessible(true);
    field.set(target, logger);
  }
}
