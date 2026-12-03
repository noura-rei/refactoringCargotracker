package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import org.eclipse.cargotracker.application.util.DateConverter;
import org.eclipse.cargotracker.domain.model.cargo.Leg;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.voyage.Voyage;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.junit.jupiter.api.Test;

class LegDtoAssemblerTest {

  @Test
  void toDto_mapsLegAndFormatsTimesInAssembler() throws Exception {
    Leg domainLeg = mock(Leg.class);
    Voyage voyage = mock(Voyage.class);
    VoyageNumber voyageNumber = mock(VoyageNumber.class);
    Location loadLocation = mock(Location.class);
    Location unloadLocation = mock(Location.class);
    LocationDtoAssembler locationAssembler = mock(LocationDtoAssembler.class);
    LocalDateTime loadTime = LocalDateTime.of(2026, 12, 3, 10, 30);
    LocalDateTime unloadTime = LocalDateTime.of(2026, 12, 4, 11, 45);
    when(domainLeg.getVoyage()).thenReturn(voyage);
    when(voyage.getVoyageNumber()).thenReturn(voyageNumber);
    when(voyageNumber.getIdString()).thenReturn("V100");
    when(domainLeg.getLoadLocation()).thenReturn(loadLocation);
    when(domainLeg.getUnloadLocation()).thenReturn(unloadLocation);
    when(domainLeg.getLoadTime()).thenReturn(loadTime);
    when(domainLeg.getUnloadTime()).thenReturn(unloadTime);
    when(locationAssembler.toDto(loadLocation))
        .thenReturn(
            new org.eclipse.cargotracker.interfaces.booking.facade.dto.Location(
                "USCHI", "Chicago"));
    when(locationAssembler.toDto(unloadLocation))
        .thenReturn(
            new org.eclipse.cargotracker.interfaces.booking.facade.dto.Location(
                "SESTO", "Stockholm"));
    LegDtoAssembler assembler = new LegDtoAssembler();
    setField(assembler, "locationDtoAssembler", locationAssembler);

    org.eclipse.cargotracker.interfaces.booking.facade.dto.Leg result = assembler.toDto(domainLeg);

    assertEquals("V100", result.getVoyageNumber());
    assertEquals("USCHI", result.getFromUnLocode());
    assertEquals("SESTO", result.getToUnLocode());
    assertEquals(DateConverter.toString(loadTime), result.getLoadTime());
    assertEquals(DateConverter.toString(unloadTime), result.getUnloadTime());
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
