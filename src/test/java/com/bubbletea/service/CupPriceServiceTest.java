package com.bubbletea.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Drink;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.model.Ice;
import com.bubbletea.model.Size;
import com.bubbletea.model.Topping;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the cup price rules. Plain JUnit with Mockito stubs: no
 * Spring context and no database. The cases are the ones of the team plan:
 * hot fruit tea, smoothie with two toppings, duplicate topping and the
 * reference price 2200 for D01 large with pearl and pudding.
 */
class CupPriceServiceTest {

    private final CupPriceService rules = new CupPriceService();

    private Drink drink(DrinkKind kind, int priceMFen) {
        Drink drink = mock(Drink.class);
        when(drink.getKind()).thenReturn(kind);
        when(drink.getPriceMFen()).thenReturn(priceMFen);
        return drink;
    }

    private Topping topping(int priceFen) {
        Topping topping = mock(Topping.class);
        when(topping.getPriceFen()).thenReturn(priceFen);
        return topping;
    }

    @Test
    void hotIceIsRejectedForAFruitTea() {
        BusinessException error = assertThrows(BusinessException.class,
                () -> rules.checkIce(DrinkKind.FRUIT_TEA, Ice.HOT));

        assertEquals(400, error.getStatus());
        assertEquals("ICE_NOT_ALLOWED", error.getError());
    }

    @Test
    void smoothieRejectsMoreThanOneTopping() {
        BusinessException error = assertThrows(BusinessException.class,
                () -> rules.checkToppings(DrinkKind.SMOOTHIE, List.of("PEARL", "PUDDING")));

        assertEquals(400, error.getStatus());
        assertEquals("TOO_MANY_TOPPINGS", error.getError());
    }

    @Test
    void theSameToppingCannotBeAddedTwice() {
        BusinessException error = assertThrows(BusinessException.class,
                () -> rules.checkToppings(DrinkKind.DRINK, List.of("PEARL", "PEARL")));

        assertEquals(400, error.getStatus());
        assertEquals("DUPLICATE_TOPPING", error.getError());
    }

    @Test
    void classicMilkTeaLargeWithPearlAndPuddingCosts2200Fen() {
        Drink d01 = drink(DrinkKind.DRINK, 1400);

        int priceFen = rules.priceOfCup(d01, Size.L,
                List.of(topping(200), topping(300))); // PEARL + PUDDING

        assertEquals(2200, priceFen); // 1400 + 300 (size L) + 200 + 300
    }

    @Test
    void sizeMCostsTheBasePrice() {
        assertEquals(1400, rules.basePriceFen(DrinkKind.DRINK, 1400, Size.M));
    }

    @Test
    void sizeLAddsTheExtraPriceOfTheKind() {
        assertEquals(2600, rules.basePriceFen(DrinkKind.SMOOTHIE, 2100, Size.L)); // 2100 + 500
    }

    @Test
    void aDrinkAcceptsUpToThreeToppings() {
        assertDoesNotThrow(() -> rules.checkToppings(DrinkKind.DRINK,
                List.of("PEARL", "PUDDING", "COCONUT")));
    }

    @Test
    void aSmoothieAcceptsOneTopping() {
        assertDoesNotThrow(() -> rules.checkToppings(DrinkKind.SMOOTHIE, List.of("PEARL")));
    }
}
