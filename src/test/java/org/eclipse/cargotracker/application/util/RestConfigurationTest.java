package org.eclipse.cargotracker.application.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import jakarta.ws.rs.ApplicationPath;
import java.util.Map;
import org.glassfish.jersey.server.ServerProperties;
import org.junit.jupiter.api.Test;

class RestConfigurationTest {

  @Test
  void getProperties_returnsBeanValidationErrorsEnabled() {
    RestConfiguration configuration = new RestConfiguration();

    Map<String, Object> properties = configuration.getProperties();

    assertEquals(1, properties.size());
    assertEquals(Boolean.TRUE, properties.get(ServerProperties.BV_SEND_ERROR_IN_RESPONSE));
  }

  @Test
  void applicationPath_isConfiguredAsRest() {
    ApplicationPath applicationPath = RestConfiguration.class.getAnnotation(ApplicationPath.class);

    assertNotNull(applicationPath);
    assertEquals("rest", applicationPath.value());
  }
}
