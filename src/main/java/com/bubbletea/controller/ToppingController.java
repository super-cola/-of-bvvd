package com.bubbletea.controller;

import com.bubbletea.dto.ToppingResponse;
import com.bubbletea.service.ToppingService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/toppings")
public class ToppingController {
    private final ToppingService service;

    public ToppingController(ToppingService service) {
        this.service = service;
    }

    @GetMapping
    public List<ToppingResponse> list() {
        return service.findAll();
    }
}
