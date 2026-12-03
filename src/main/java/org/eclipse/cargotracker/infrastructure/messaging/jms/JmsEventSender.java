package org.eclipse.cargotracker.infrastructure.messaging.jms;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jms.Destination;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSProducer;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class JmsEventSender {

  private static final int LOW_PRIORITY = 0;

  @Inject private JMSContext jmsContext;
  @Inject private Logger logger;

  public void send(
      Destination destination, Serializable payload, String logMessage, long timeToLive) {
    logger.log(Level.INFO, logMessage, payload);
    JMSProducer producer =
        jmsContext
            .createProducer()
            .setPriority(LOW_PRIORITY)
            .setDisableMessageID(true)
            .setDisableMessageTimestamp(true);

    if (timeToLive > 0) {
      producer.setTimeToLive(timeToLive);
    }

    producer.send(destination, payload);
  }
}
