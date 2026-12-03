package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.Leg;
import org.junit.jupiter.api.Test;

class ItineraryCandidateDtoAssemblerTest {

  @Test
  void toDto_usesSharedLegAssembler() throws Exception {
    Itinerary itinerary = mock(Itinerary.class);
    Leg domainLeg = mock(Leg.class);
    org.eclipse.cargotracker.interfaces.booking.facade.dto.Leg dtoLeg =
        mock(org.eclipse.cargotracker.interfaces.booking.facade.dto.Leg.class);
    LegDtoAssembler legDtoAssembler = mock(LegDtoAssembler.class);
    when(itinerary.getLegs()).thenReturn(List.of(domainLeg));
    when(legDtoAssembler.toDto(domainLeg)).thenReturn(dtoLeg);
    ItineraryCandidateDtoAssembler assembler = new ItineraryCandidateDtoAssembler();
    setField(assembler, "legDtoAssembler", legDtoAssembler);

    org.eclipse.cargotracker.interfaces.booking.facade.dto.RouteCandidate result =
        assembler.toDto(itinerary);

    assertSame(dtoLeg, result.getLegs().get(0));
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
