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

    /** Item IDs are ASCII letters, digits and hyphens (max 16), the same rule the order service applies. */
    private static final java.util.regex.Pattern ITEM_ID = java.util.regex.Pattern.compile("[A-Za-z0-9-]{1,16}");

    public Item findById(String id) {
        String trimmed = id.trim();
        // Any other ID cannot exist; rejecting it here also avoids the database's accent-insensitive matching.
        if (!ITEM_ID.matcher(trimmed).matches()) {
            throw new ItemNotFoundException(id);
        }
        return mapper.findById(trimmed)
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
