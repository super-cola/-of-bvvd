package com.bubbletea.service;

import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.DrinkResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.dto.SuggestionResponse;
import com.bubbletea.dto.SuggestionResponse.Source;
import com.bubbletea.dto.ToppingResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.service.SuggestionAiClient.Candidate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class SuggestionService {

    private static final int MAX_CANDIDATES = 5;

    private final OrderQueryService orders;
    private final DrinkService drinks;
    private final ToppingService toppings;
    private final CupPriceService cupRules;
    private final SuggestionAiClient ai;

    public SuggestionService(OrderQueryService orders, DrinkService drinks, ToppingService toppings,
            CupPriceService cupRules, SuggestionAiClient ai) {
        this.orders = orders;
        this.drinks = drinks;
        this.toppings = toppings;
        this.cupRules = cupRules;
        this.ai = ai;
    }

    public SuggestionResponse suggest(long customerId) {
        List<OrderResponse> history = orders.findByCustomerId(customerId);
        List<DrinkResponse> menu = drinks.findAll();
        List<Candidate> candidates = candidates(history, menu);
        if (candidates.isEmpty()) {
            DrinkResponse cheapest = menu.stream()
                    .min(Comparator.comparingInt(DrinkResponse::priceMFen).thenComparing(DrinkResponse::id))
                    .orElseThrow(() -> new BusinessException(404, "EMPTY_MENU", "The menu has no drinks"));
            return new SuggestionResponse(cheapest.id(), cheapest.name(), List.of(), Source.MENU);
        }

        OptionalInt choice = ai.choose(candidates);
        Candidate pick = candidates.get(choice.orElse(0));
        return new SuggestionResponse(pick.drinkId(), pick.drinkName(), pick.toppings(),
                choice.isPresent() ? Source.AI : Source.HISTORY);
    }

    private List<Candidate> candidates(List<OrderResponse> history, List<DrinkResponse> menu) {
        List<CupResponse> paidCups = history.stream()
                .filter(order -> order.status() == OrderStatus.PAID)
                .flatMap(order -> order.cups().stream())
                .toList();
        if (paidCups.isEmpty()) {
            return List.of();
        }

        Map<String, DrinkResponse> drinksById = menu.stream()
                .collect(Collectors.toMap(DrinkResponse::id, Function.identity()));
        Set<String> availableToppings = toppings.findAll().stream()
                .map(ToppingResponse::code)
                .collect(Collectors.toSet());

        // History is newest first. The stable sort retains that order among tied counts.
        Map<CupChoice, Integer> counts = new LinkedHashMap<>();
        for (CupResponse cup : paidCups) {
            DrinkResponse drink = drinksById.get(cup.drinkId());
            if (drink != null && availableToppings.containsAll(cup.toppings()) && validToppings(drink, cup)) {
                CupChoice choice = new CupChoice(cup.drinkId(), cup.toppings().stream().sorted().toList());
                counts.merge(choice, 1, Integer::sum);
            }
        }

        return counts.entrySet().stream()
                .sorted(Map.Entry.<CupChoice, Integer>comparingByValue().reversed())
                .limit(MAX_CANDIDATES)
                .map(entry -> new Candidate(entry.getKey().drinkId(), drinksById.get(entry.getKey().drinkId()).name(),
                        entry.getKey().toppings(), entry.getValue()))
                .toList();
    }

    private boolean validToppings(DrinkResponse drink, CupResponse cup) {
        try {
            cupRules.checkToppings(drink.kind(), cup.toppings());
            return true;
        } catch (BusinessException exception) {
            return false;
        }
    }

    private record CupChoice(String drinkId, List<String> toppings) {}
}
