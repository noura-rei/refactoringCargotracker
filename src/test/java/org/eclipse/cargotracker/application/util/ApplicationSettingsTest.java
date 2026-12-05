package org.eclipse.cargotracker.application.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ApplicationSettingsTest {

  @Test
  void isSampleLoaded_onNewSettings_returnsFalse() {
    ApplicationSettings settings = new ApplicationSettings();

    assertFalse(settings.isSampleLoaded());
  }

  @Test
  void setSampleLoaded_withTrue_updatesProperty() {
    ApplicationSettings settings = new ApplicationSettings();

    settings.setSampleLoaded(true);

    assertTrue(settings.isSampleLoaded());
  }

  @Test
  void setSampleLoaded_withFalse_updatesProperty() {
    ApplicationSettings settings = new ApplicationSettings();
    settings.setSampleLoaded(true);

    settings.setSampleLoaded(false);

    assertFalse(settings.isSampleLoaded());
  }
}
