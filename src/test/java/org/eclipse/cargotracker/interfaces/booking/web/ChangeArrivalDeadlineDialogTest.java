package org.eclipse.cargotracker.interfaces.booking.web;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.primefaces.PrimeFaces;
import org.primefaces.event.SelectEvent;

class ChangeArrivalDeadlineDialogTest {

  @Test
  void showDialog_withTrackingId_opensDeadlineDialogWithConfiguration() {
    PrimeFaces primeFaces = mock(PrimeFaces.class);
    PrimeFaces.Dialog dialog = mock(PrimeFaces.Dialog.class);
    when(primeFaces.dialog()).thenReturn(dialog);
    Map<String, Object> options =
        Map.of(
            "modal", true,
            "draggable", true,
            "resizable", false,
            "contentWidth", 460,
            "contentHeight", 440);
    Map<String, List<String>> params = Map.of("trackingId", List.of("TRACK-1"));

    try (var primeFacesMock = mockStatic(PrimeFaces.class)) {
      primeFacesMock.when(PrimeFaces::current).thenReturn(primeFaces);

      new ChangeArrivalDeadlineDialog().showDialog("TRACK-1");

      verify(dialog)
          .openDynamic(eq("/admin/dialogs/change_arrival_deadline.xhtml"), eq(options), eq(params));
    }
  }

  @Test
  void handleReturn_withNullEvent_doesNothing() {
    ChangeArrivalDeadlineDialog dialog = new ChangeArrivalDeadlineDialog();

    assertDoesNotThrow(() -> dialog.handleReturn((SelectEvent) null));
  }

  @Test
  void cancel_closesDynamicDialogWithEmptyOutcome() {
    PrimeFaces primeFaces = mock(PrimeFaces.class);
    PrimeFaces.Dialog dialog = mock(PrimeFaces.Dialog.class);
    when(primeFaces.dialog()).thenReturn(dialog);

    try (var primeFacesMock = mockStatic(PrimeFaces.class)) {
      primeFacesMock.when(PrimeFaces::current).thenReturn(primeFaces);

      new ChangeArrivalDeadlineDialog().cancel();

      verify(dialog).closeDynamic("");
    }
  }
}
