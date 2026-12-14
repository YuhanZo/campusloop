package com.campusloop.order.inventory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

/** HTTP client for the inventory-management service. Adapted from the Lab 7-9 order-processing service. */
@Component
public class InventoryClient {

    private final RestClient client;

    public InventoryClient(RestClient.Builder builder, @Value("${inventory.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory timeouts = new SimpleClientHttpRequestFactory();
        timeouts.setConnectTimeout(Duration.ofSeconds(2));
        timeouts.setReadTimeout(Duration.ofSeconds(5));
        this.client = builder.baseUrl(baseUrl).requestFactory(timeouts).build();
    }

    /**
     * Returns the item with its current stock (zero included); the caller decides if it is enough.
     *
     * @throws ItemNotFoundException         if inventory answers 404
     * @throws InventoryUnavailableException if inventory cannot be reached or answers unexpectedly
     */
    public InventoryItem getItem(String itemId) {
        InventoryItem item;
        try {
            item = client.get()
                    .uri("/api/inventory/items/{id}", itemId)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(), (request, response) -> {
                        throw new ItemNotFoundException(itemId);
                    })
                    .body(InventoryItem.class);
        } catch (RestClientException e) {
            throw new InventoryUnavailableException("Inventory call failed for " + itemId, e);
        }
        if (item == null || item.id() == null || item.name() == null || item.price() == null
                || item.price().signum() < 0 || item.availableQuantity() == null || item.availableQuantity() < 0) {
            throw new InventoryUnavailableException("Inventory returned an incomplete item for " + itemId, null);
        }
        return item;
    }
}
