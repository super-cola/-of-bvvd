package com.bubbletea.dto;

import com.bubbletea.model.Drink;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.service.PriceRules;

public record DrinkResponse(String id, String name, DrinkKind kind, int priceMFen, int priceLFen) {
    public static DrinkResponse from(Drink drink) {
        return new DrinkResponse(drink.getId(), drink.getName(), drink.getKind(), drink.getPriceMFen(),
                PriceRules.priceLFen(drink.getKind(), drink.getPriceMFen()));
    }
}
