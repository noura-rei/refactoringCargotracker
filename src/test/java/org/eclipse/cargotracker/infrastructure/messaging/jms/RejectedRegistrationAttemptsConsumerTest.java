package org.eclipse.cargotracker.infrastructure.messaging.jms;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.jms.Message;
import java.lang.reflect.Field;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class RejectedRegistrationAttemptsConsumerTest {

  @Test
  void onMessage_withStringBody_logsRejectedAttempt() throws Exception {
    Logger logger = mock(Logger.class);
    Message message = mock(Message.class);
    when(message.getBody(String.class)).thenReturn("TRACK-3");
    RejectedRegistrationAttemptsConsumer consumer = new RejectedRegistrationAttemptsConsumer();
    setLogger(consumer, logger);

    consumer.onMessage(message);

    verify(logger)
        .log(Level.INFO, "Rejected registration attempt of cargo with tracking ID {0}.", "TRACK-3");
  }

  private static void setLogger(Object target, Logger logger) throws Exception {
    Field field = AbstractCargoMessageConsumer.class.getDeclaredField("logger");
    field.setAccessible(true);
    field.set(target, logger);
  }
}
