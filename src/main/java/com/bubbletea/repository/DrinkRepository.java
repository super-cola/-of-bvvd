package com.bubbletea.repository;

import com.bubbletea.model.Drink;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DrinkRepository extends JpaRepository<Drink, String> {
    List<Drink> findAllByOrderByPriceMFenAsc();
}
