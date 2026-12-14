package com.example.restaurant;

import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class MenuService {
    private final Map<String, Double> menu = Map.of(
            "pizza", 120.0,
            "burger", 90.0);

    public Optional<Double> findPrice(String item) {
        return Optional.ofNullable(menu.get(item));
    }
}
