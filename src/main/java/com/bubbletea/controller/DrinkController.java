package com.bubbletea.controller;

import com.bubbletea.dto.DrinkResponse;
import com.bubbletea.service.DrinkService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drinks")
public class DrinkController {
    private final DrinkService service;

    public DrinkController(DrinkService service) {
        this.service = service;
    }

    @GetMapping
    public List<DrinkResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DrinkResponse> get(@PathVariable String id) {
        return ResponseEntity.ok(service.findById(id));
    }
}
