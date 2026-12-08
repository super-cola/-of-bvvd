package com.bubbletea.dto;

import com.bubbletea.model.Cup;
import com.bubbletea.model.Ice;
import com.bubbletea.model.Size;

import java.util.Arrays;
import java.util.List;

/**
 * One cup as sent to the frontend. In the JSON the toppings are a list; in
 * the database they are one comma-separated text, and an empty text means no
 * topping (not one empty topping).
 */
public record CupResponse(
        Long id,
        String drinkId,
        String drinkName,
        Size size,
        Ice ice,
        List<String> toppings,
        int priceFen) {

    /** Builds the response of a cup from the entity and the drink name. */
    public static CupResponse of(Cup cup, String drinkName) {
        String text = cup.getToppings();
        List<String> toppingList = (text == null || text.isEmpty())
                ? List.of()
                : Arrays.asList(text.split(","));
        return new CupResponse(cup.getId(), cup.getDrinkId(), drinkName,
                cup.getSize(), cup.getIce(), toppingList, cup.getPriceFen());
    }
}
