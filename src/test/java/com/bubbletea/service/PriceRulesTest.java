package com.bubbletea.service;

import com.bubbletea.model.DrinkKind;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PriceRulesTest {
    @Test
    void sizeLOfADrinkCosts300More() {
        assertEquals(1700, PriceRules.priceLFen(DrinkKind.DRINK, 1400));
    }

    @Test
    void sizeLOfAFruitTeaCosts400More() {
        assertEquals(2200, PriceRules.priceLFen(DrinkKind.FRUIT_TEA, 1800));
    }

    @Test
    void sizeLOfASmoothieCosts500More() {
        assertEquals(2700, PriceRules.priceLFen(DrinkKind.SMOOTHIE, 2200));
    }
}
