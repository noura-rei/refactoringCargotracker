package org.eclipse.cargotracker.infrastructure.messaging.jms;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.jms.Destination;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSProducer;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class JmsEventSenderTest {

  @Test
  void send_withoutTimeToLive_configuresProducerLogsAndSendsPayload() throws Exception {
    JMSContext context = mock(JMSContext.class);
    JMSProducer producer = producer(context);
    Logger logger = mock(Logger.class);
    Destination destination = mock(Destination.class);
    String payload = "TRACK-1";
    JmsEventSender sender = sender(context, logger);

    sender.send(destination, payload, "Cargo was handled {0}", 0);

    verify(logger).log(Level.INFO, "Cargo was handled {0}", payload);
    verify(producer).setPriority(0);
    verify(producer).setDisableMessageID(true);
    verify(producer).setDisableMessageTimestamp(true);
    verify(producer).send(destination, (Serializable) payload);
  }

  @Test
  void send_withTimeToLive_configuresExpiration() throws Exception {
    JMSContext context = mock(JMSContext.class);
    JMSProducer producer = producer(context);
    JmsEventSender sender = sender(context, mock(Logger.class));
    Destination destination = mock(Destination.class);

    sender.send(destination, "payload", "message {0}", 1000);

    verify(producer).setTimeToLive(1000);
    verify(producer).send(destination, (Serializable) "payload");
  }

  private static JMSProducer producer(JMSContext context) {
    JMSProducer producer = mock(JMSProducer.class);
    when(context.createProducer()).thenReturn(producer);
    when(producer.setPriority(0)).thenReturn(producer);
    when(producer.setDisableMessageID(true)).thenReturn(producer);
    when(producer.setDisableMessageTimestamp(true)).thenReturn(producer);
    when(producer.setTimeToLive(1000)).thenReturn(producer);
    return producer;
  }

  private static JmsEventSender sender(JMSContext context, Logger logger) throws Exception {
    JmsEventSender sender = new JmsEventSender();
    setField(sender, "jmsContext", context);
    setField(sender, "logger", logger);
    return sender;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
