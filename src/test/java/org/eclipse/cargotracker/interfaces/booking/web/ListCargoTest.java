package org.eclipse.cargotracker.interfaces.booking.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoQueryFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;
import org.junit.jupiter.api.Test;

class ListCargoTest {

  @Test
  void init_withCargoInEveryCategory_splitsCargoIntoLists() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    CargoRoute notRouted = cargoRoute(false, false);
    CargoRoute unclaimed = cargoRoute(true, false);
    CargoRoute claimedRouted = cargoRoute(true, true);
    CargoRoute claimedUnrouted = cargoRoute(false, true);
    when(facade.listAllCargos())
        .thenReturn(List.of(notRouted, unclaimed, claimedRouted, claimedUnrouted));
    ListCargo listCargo = new ListCargo();
    setField(listCargo, "cargoQueryFacade", facade);

    listCargo.init();

    assertEquals(List.of(notRouted, claimedUnrouted), listCargo.getNotRoutedCargos());
    assertEquals(List.of(unclaimed), listCargo.getRoutedUnclaimedCargos());
    assertEquals(List.of(claimedRouted, claimedUnrouted), listCargo.getClaimedCargos());
  }

  @Test
  void init_withEmptyCargoList_exposesEmptyCategories() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    when(facade.listAllCargos()).thenReturn(List.of());
    ListCargo listCargo = new ListCargo();
    setField(listCargo, "cargoQueryFacade", facade);

    listCargo.init();

    assertEquals(List.of(), listCargo.getNotRoutedCargos());
    assertEquals(List.of(), listCargo.getRoutedUnclaimedCargos());
    assertEquals(List.of(), listCargo.getClaimedCargos());
  }

  @Test
  void init_usesSingleFacadeResultForAllCategories() throws Exception {
    CargoQueryFacade facade = mock(CargoQueryFacade.class);
    List<CargoRoute> cargos = List.of(cargoRoute(false, false));
    when(facade.listAllCargos()).thenReturn(cargos);
    ListCargo listCargo = new ListCargo();
    setField(listCargo, "cargoQueryFacade", facade);

    listCargo.init();

    assertSame(cargos.get(0), listCargo.getNotRoutedCargos().get(0));
  }

  private static CargoRoute cargoRoute(boolean routed, boolean claimed) {
    CargoRoute route = mock(CargoRoute.class);
    when(route.isRouted()).thenReturn(routed);
    when(route.isClaimed()).thenReturn(claimed);
    return route;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
