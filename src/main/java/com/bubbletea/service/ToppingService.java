package com.bubbletea.service;

import com.bubbletea.dto.ToppingResponse;
import com.bubbletea.repository.ToppingRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ToppingService {
    private final ToppingRepository repository;

    public ToppingService(ToppingRepository repository) {
        this.repository = repository;
    }

    public List<ToppingResponse> findAll() {
        return repository.findAll().stream().map(ToppingResponse::from).toList();
    }
}
