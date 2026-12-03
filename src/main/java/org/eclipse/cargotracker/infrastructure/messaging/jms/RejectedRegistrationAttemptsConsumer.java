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
          propertyValue = "java:app/jms/RejectedRegistrationAttemptsQueue")
    })
public class RejectedRegistrationAttemptsConsumer extends AbstractCargoMessageConsumer {

  @Override
  protected String logMessage() {
    return "Rejected registration attempt of cargo with tracking ID {0}.";
  }
}
