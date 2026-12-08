package com.bubbletea.service;

import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Drink;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.model.Ice;
import com.bubbletea.model.Size;
import com.bubbletea.model.Topping;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The price and composition rules of a cup (level 2, owned by member B).
 *
 * The server computes every price in integer fen and never trusts a price sent
 * by the frontend. The price of the size L reuses PriceRules.priceLFen
 * (member A), so the +300 / +400 / +500 rules live in one single place.
 * All the methods are plain rules without a database, so they can be
 * unit-tested without any Spring context.
 *
 * Unknown topping codes are NOT checked here: the order service (next step)
 * loads them from the database and throws INVALID_DATA when a code does not
 * exist.
 */
@Service
public class CupPriceService {

    private static final Set<Ice> ICE_FOR_DRINK =
            EnumSet.of(Ice.HOT, Ice.NONE, Ice.LESS, Ice.NORMAL);
    private static final Set<Ice> ICE_FOR_FRUIT_TEA =
            EnumSet.of(Ice.NONE, Ice.LESS, Ice.NORMAL);
    private static final Set<Ice> ICE_FOR_SMOOTHIE =
            EnumSet.of(Ice.NORMAL);

    private static final int MAX_TOPPINGS_DRINK = 3;
    private static final int MAX_TOPPINGS_FRUIT_TEA = 3;
    private static final int MAX_TOPPINGS_SMOOTHIE = 1;

    /**
     * Price of a drink in the given size, in fen. The size M costs the base
     * price, the size L adds the kind-specific extra from PriceRules.
     */
    public int basePriceFen(DrinkKind kind, int priceMFen, Size size) {
        if (size == Size.L) {
            return PriceRules.priceLFen(kind, priceMFen);
        }
        return priceMFen;
    }

    /**
     * Checks the ice level of a cup for a drink kind and throws
     * ICE_NOT_ALLOWED when it is not allowed (for example HOT for a
     * FRUIT_TEA, or LESS for a SMOOTHIE).
     */
    public void checkIce(DrinkKind kind, Ice ice) {
        if (ice == null || !allowedIce(kind).contains(ice)) {
            throw new BusinessException(400, "ICE_NOT_ALLOWED",
                    "Ice " + ice + " is not allowed for a " + kind);
        }
    }

    /**
     * Checks the topping list of a cup: throws TOO_MANY_TOPPINGS when there
     * are more than the maximum of the drink kind, and DUPLICATE_TOPPING when
     * the same code appears twice. The caller checks unknown codes against
     * the database (INVALID_DATA).
     */
    public void checkToppings(DrinkKind kind, List<String> toppingCodes) {
        if (toppingCodes == null) {
            toppingCodes = List.of();
        }
        if (toppingCodes.size() > maxToppings(kind)) {
            throw new BusinessException(400, "TOO_MANY_TOPPINGS",
                    "A " + kind + " accepts at most " + maxToppings(kind) + " topping(s)");
        }
        Set<String> uniqueCodes = new HashSet<>(toppingCodes);
        if (uniqueCodes.size() < toppingCodes.size()) {
            throw new BusinessException(400, "DUPLICATE_TOPPING",
                    "The same topping cannot be added twice");
        }
    }

    /**
     * Total price of a cup in fen: the price of the drink in this size plus
     * the price of every topping.
     */
    public int priceOfCup(Drink drink, Size size, List<Topping> toppings) {
        int priceFen = basePriceFen(drink.getKind(), drink.getPriceMFen(), size);
        for (Topping topping : toppings) {
            priceFen += topping.getPriceFen();
        }
        return priceFen;
    }

    private Set<Ice> allowedIce(DrinkKind kind) {
        return switch (kind) {
            case DRINK -> ICE_FOR_DRINK;
            case FRUIT_TEA -> ICE_FOR_FRUIT_TEA;
            case SMOOTHIE -> ICE_FOR_SMOOTHIE;
        };
    }

    private int maxToppings(DrinkKind kind) {
        return switch (kind) {
            case DRINK -> MAX_TOPPINGS_DRINK;
            case FRUIT_TEA -> MAX_TOPPINGS_FRUIT_TEA;
            case SMOOTHIE -> MAX_TOPPINGS_SMOOTHIE;
        };
    }
}
