package com.campusloop.inventory.domain;

import com.campusloop.inventory.data.InventoryMapper;
import com.campusloop.inventory.data.ItemRow;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/** Reads items from the ITEM table. Adapted from the Lab 7-8 inventory-management service. */
@Service
public class InventoryService {

    private final InventoryMapper mapper;

    public InventoryService(InventoryMapper mapper) {
        this.mapper = mapper;
    }

    public List<Item> findAll() {
        return mapper.findAll().stream().map(ItemRow::toItem).toList();
    }

    public Item findById(String id) {
        return mapper.findById(id.trim())
                .map(ItemRow::toItem)
                .orElseThrow(() -> new ItemNotFoundException(id));
    }

    /** Case-insensitive substring match on the name; LIKE wildcards in the input match literally. */
    public List<Item> findByName(String name) {
        String needle = name.trim().toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return mapper.findByName("%" + needle + "%").stream().map(ItemRow::toItem).toList();
    }
}
