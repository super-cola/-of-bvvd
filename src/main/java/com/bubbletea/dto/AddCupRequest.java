package com.bubbletea.dto;

import com.bubbletea.model.Ice;
import com.bubbletea.model.Size;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Body of POST /api/orders/{id}/cups. The frontend never sends a price: the
 * server computes it with CupPriceService. A wrong enum value (for example
 * size "XL") is rejected with INVALID_DATA by the global error handler.
 */
public record AddCupRequest(
        @NotBlank String drinkId,
        @NotNull Size size,
        @NotNull Ice ice,
        List<String> toppings) {
}
