package com.foodapp.controller;

import com.foodapp.dto.MenuItemRequest;
import com.foodapp.entity.MenuItem;
import com.foodapp.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    // USER – View menu
    @GetMapping
    public ResponseEntity<List<MenuItem>> getMenu() {
        return ResponseEntity.ok(menuService.getAllAvailableItems());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<MenuItem>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(menuService.getByCategory(category));
    }

    // ADMIN – Add menu item
    @PostMapping
    public ResponseEntity<MenuItem> addMenu(@RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(menuService.addMenuItem(request));
    }

    // ADMIN – Delete menu item
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMenu(@PathVariable Long id) {
        menuService.deleteMenuItem(id);
        return ResponseEntity.ok("Menu item deleted");
    }
}
