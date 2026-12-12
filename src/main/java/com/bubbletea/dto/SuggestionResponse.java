package com.bubbletea.dto;

import java.util.List;

public record SuggestionResponse(String drinkId, String drinkName, List<String> toppings, Source source) {
    public enum Source {
        AI, HISTORY, MENU
    }
}
