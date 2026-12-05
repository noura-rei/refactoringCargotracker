package org.eclipse.cargotracker.interfaces;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.annotation.FacesConfig;
import org.junit.jupiter.api.Test;

class FacesConfigurationTest {

  @Test
  void constructor_createsFacesConfiguration() {
    assertNotNull(new FacesConfiguration());
  }

  @Test
  void class_annotations_enableFacesAndApplicationScope() {
    assertTrue(FacesConfiguration.class.isAnnotationPresent(FacesConfig.class));
    assertTrue(FacesConfiguration.class.isAnnotationPresent(ApplicationScoped.class));
  }
}
