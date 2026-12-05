package org.eclipse.cargotracker.infrastructure.messaging.jms;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;

@MessageDriven(
    activationConfig = {
      @ActivationConfigProperty(
          propertyName = "destinationType",
          propertyValue = "jakarta.jms.Queue"),
      @ActivationConfigProperty(
          propertyName = "destinationLookup",
          propertyValue = "java:app/jms/DeliveredCargoQueue")
    })
public class DeliveredCargoConsumer extends AbstractCargoMessageConsumer {

  @Override
  protected String logMessage() {
    return "Cargo with tracking ID {0} delivered.";
  }
}
