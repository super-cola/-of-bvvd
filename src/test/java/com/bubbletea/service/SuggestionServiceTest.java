package com.bubbletea.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.DrinkResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.dto.SuggestionResponse;
import com.bubbletea.dto.SuggestionResponse.Source;
import com.bubbletea.dto.ToppingResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.model.Ice;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;
import com.bubbletea.model.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SuggestionServiceTest {

    private final OrderQueryService orders = mock(OrderQueryService.class);
    private final DrinkService drinks = mock(DrinkService.class);
    private final ToppingService toppings = mock(ToppingService.class);
    private final SuggestionAiClient ai = mock(SuggestionAiClient.class);
    private final SuggestionService service = new SuggestionService(orders, drinks, toppings, new CupPriceService(), ai);

    @BeforeEach
    void setUp() {
        when(drinks.findAll()).thenReturn(List.of(
                new DrinkResponse("D01", "Classic Milk Tea", DrinkKind.DRINK, 1400, 1700),
                new DrinkResponse("D03", "Mango Fruit Tea", DrinkKind.FRUIT_TEA, 1800, 2200)));
        when(toppings.findAll()).thenReturn(List.of(
                new ToppingResponse("PEARL", 200), new ToppingResponse("PUDDING", 300)));
    }

    @Test
    void usesTheCheapestMenuDrinkWhenTheCustomerHasNoPaidCups() {
        when(orders.findByCustomerId(7L)).thenReturn(List.of(
                order(OrderStatus.CANCELLED, cup("D03", "PEARL"))));

        assertEquals(new SuggestionResponse("D01", "Classic Milk Tea", List.of(), Source.MENU),
                service.suggest(7L));
        verifyNoInteractions(ai);
    }

    @Test
    void combinesRepeatedChoicesAndIgnoresUnpaidAndRetiredToppings() {
        when(orders.findByCustomerId(7L)).thenReturn(List.of(
                order(OrderStatus.NEW, cup("D03", "PEARL")),
                order(OrderStatus.PAID, cup("D03", "PEARL"), cup("D03", "RETIRED")),
                order(OrderStatus.PAID, cup("D01", "PUDDING", "PEARL")),
                order(OrderStatus.PAID, cup("D01", "PEARL", "PUDDING"))));
        when(ai.choose(anyList())).thenReturn(OptionalInt.empty());

        assertEquals(new SuggestionResponse("D01", "Classic Milk Tea", List.of("PEARL", "PUDDING"),
                Source.HISTORY), service.suggest(7L));
    }

    @Test
    void returnsTheValidCupSelectedByTheProvider() {
        when(orders.findByCustomerId(7L)).thenReturn(List.of(
                order(OrderStatus.PAID, cup("D01", "PEARL")),
                order(OrderStatus.PAID, cup("D03", "PUDDING"))));
        when(ai.choose(anyList())).thenReturn(OptionalInt.of(1));

        assertEquals(new SuggestionResponse("D03", "Mango Fruit Tea", List.of("PUDDING"), Source.AI),
                service.suggest(7L));
    }

    @Test
    void preservesTheUnknownCustomerErrorAndMakesNoProviderCall() {
        when(orders.findByCustomerId(7L)).thenThrow(new BusinessException(404, "UNKNOWN_CUSTOMER", "Unknown customer"));

        assertEquals("UNKNOWN_CUSTOMER", assertThrows(BusinessException.class, () -> service.suggest(7L)).getError());
        verifyNoInteractions(ai);
    }

    private OrderResponse order(OrderStatus status, CupResponse... cups) {
        return new OrderResponse(1L, 7L, status, List.of(cups), 1800, 0, 1800,
                Promotion.NONE, LocalDateTime.of(2026, 12, 8, 14, 30));
    }

    private CupResponse cup(String drinkId, String... toppings) {
        return new CupResponse(1L, drinkId, "", Size.M, Ice.NORMAL, List.of(toppings), 1800);
    }
}
