package org.eclipse.cargotracker.infrastructure.messaging.jms;

import jakarta.inject.Inject;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import java.util.logging.Level;
import java.util.logging.Logger;

abstract class AbstractCargoMessageConsumer implements MessageListener {

  @Inject private Logger logger;

  protected abstract String logMessage();

  @Override
  public void onMessage(Message message) {
    try {
      logger.log(Level.INFO, logMessage(), message.getBody(String.class));
    } catch (JMSException exception) {
      logger.log(Level.WARNING, "Error processing message.", exception);
    }
  }
}
