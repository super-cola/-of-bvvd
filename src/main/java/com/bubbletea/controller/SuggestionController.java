package com.bubbletea.controller;

import com.bubbletea.dto.SuggestionResponse;
import com.bubbletea.service.SuggestionService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SuggestionController {

    private final SuggestionService suggestions;

    public SuggestionController(SuggestionService suggestions) {
        this.suggestions = suggestions;
    }

    @GetMapping("/api/customers/{id}/suggestion")
    public ResponseEntity<SuggestionResponse> suggest(@PathVariable long id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(suggestions.suggest(id));
    }
}
