package com.bubbletea.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Body of POST /api/orders. A missing customerId is rejected by validation
 * with INVALID_DATA; an id that does not exist is UNKNOWN_CUSTOMER (400,
 * because the id comes in the body).
 */
public record CreateOrderRequest(@NotNull Long customerId) {
}
