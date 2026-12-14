package com.example.restaurant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/menu")
public class MenuController {
    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/price")
    public ResponseEntity<Double> getPrice(@RequestParam String item) {
        double price = menuService.findPrice(item)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not on the menu"));
        return ResponseEntity.ok(price);
    }
}
