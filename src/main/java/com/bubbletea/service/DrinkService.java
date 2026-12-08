package com.bubbletea.service;

import com.bubbletea.dto.DrinkResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Drink;
import com.bubbletea.repository.DrinkRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DrinkService {
    private final DrinkRepository repository;

    public DrinkService(DrinkRepository repository) {
        this.repository = repository;
    }

    public List<DrinkResponse> findAll() {
        return repository.findAllByOrderByPriceMFenAsc().stream().map(DrinkResponse::from).toList();
    }

    private Drink findDrink(String id) {
        return repository.findById(id).orElseThrow(() ->
                new BusinessException(404, "UNKNOWN_DRINK", "Drink " + id + " does not exist"));
    }

    public DrinkResponse findById(String id) {
        return DrinkResponse.from(findDrink(id));
    }
}
