package com.campusloop.inventory.api;

import com.campusloop.inventory.domain.InventoryService;
import com.campusloop.inventory.domain.Item;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/inventory/items", produces = MediaType.APPLICATION_JSON_VALUE)
public class InventoryController {

    private final InventoryService inventory;

    public InventoryController(InventoryService inventory) {
        this.inventory = inventory;
    }

    /** All items, or those whose name contains {@code name} (case-insensitive). No match returns []. */
    @GetMapping
    public List<Item> list(@RequestParam(required = false) String name) {
        return (name == null || name.isBlank()) ? inventory.findAll() : inventory.findByName(name);
    }

    @GetMapping("/{id}")
    public Item get(@PathVariable String id) {
        return inventory.findById(id);
    }
}
