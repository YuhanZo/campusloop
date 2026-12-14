package com.campusloop.inventory.api;

import com.campusloop.inventory.domain.InventoryService;
import com.campusloop.inventory.domain.Item;
import com.campusloop.inventory.domain.ItemNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** HTTP contract of the controller and error handler, with the service mocked. */
@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    InventoryService inventory;

    private static Item item(String id) {
        return new Item(id, "Item " + id, "desc", "Good", new BigDecimal("10.00"), 1, null,
                new Item.Category("textbooks", "Textbooks"), new Item.Seller(1, "Maya R.", "ME", "Junior"));
    }

    @Test
    void blankNameListsAll() throws Exception {
        when(inventory.findAll()).thenReturn(List.of(item("cl-001")));
        mvc.perform(get("/api/inventory/items").param("name", " "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("cl-001"));
        verify(inventory).findAll();
    }

    @Test
    void nameDelegatesToSearch() throws Exception {
        when(inventory.findByName("calc")).thenReturn(List.of());
        mvc.perform(get("/api/inventory/items").param("name", "calc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        verify(inventory).findByName("calc");
    }

    @Test
    void notFoundUsesErrorBody() throws Exception {
        when(inventory.findById("x")).thenThrow(new ItemNotFoundException("x"));
        mvc.perform(get("/api/inventory/items/x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ITEM_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Item not found: x"))
                .andExpect(jsonPath("$.details").isMap())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void unexpectedErrorHidesInternals() throws Exception {
        when(inventory.findAll()).thenThrow(new IllegalStateException("SQL secret detail"));
        mvc.perform(get("/api/inventory/items"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Something went wrong. Please try again."))
                .andExpect(jsonPath("$.details").isMap())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void unknownPathUsesErrorBody() throws Exception {
        mvc.perform(get("/api/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.details").isMap())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void wrongMethodUsesErrorBodyAndAllowHeader() throws Exception {
        mvc.perform(post("/api/inventory/items"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "GET"))
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.details").isMap())
                .andExpect(jsonPath("$.details").isEmpty());
    }
}
