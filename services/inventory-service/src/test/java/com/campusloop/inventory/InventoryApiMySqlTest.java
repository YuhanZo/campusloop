package com.campusloop.inventory;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Whole service (controller, service, MyBatis SQL) against MySQL with the seed data. AC-09, AC-10, AC-11. */
@SpringBootTest
@AutoConfigureMockMvc
class InventoryApiMySqlTest extends MySqlTestBase {

    @Autowired
    MockMvc mvc;

    @Test
    void listsAllSeededItemsWithCategoryAndSeller() throws Exception { // AC-09
        mvc.perform(get("/api/inventory/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(20)))
                .andExpect(jsonPath("$[0].id").value("cl-001"))
                .andExpect(jsonPath("$[0].price").value(45.00))
                .andExpect(jsonPath("$[0].availableQuantity").value(3))
                .andExpect(jsonPath("$[0].condition").value("Good"))
                .andExpect(jsonPath("$[0].category.name").value("Textbooks"))
                .andExpect(jsonPath("$[0].seller.displayName").value("Maya R."));
    }

    @Test
    void findsItemByIdIgnoringCase() throws Exception { // AC-10
        mvc.perform(get("/api/inventory/items/CL-002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("cl-002"))
                .andExpect(jsonPath("$.availableQuantity").value(1));
    }

    @Test
    void unknownIdReturns404WithErrorBody() throws Exception { // AC-10
        mvc.perform(get("/api/inventory/items/cl-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ITEM_NOT_FOUND"))
                .andExpect(jsonPath("$.details").isMap())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void accentedIdDoesNotMatchAnItem() throws Exception { // AC-16b: MySQL alone would match it to cl-001
        mvc.perform(get("/api/inventory/items/{id}", "\u0107l-001"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ITEM_NOT_FOUND"));
    }

    @Test
    void searchesNameCaseInsensitively() throws Exception { // AC-11
        mvc.perform(get("/api/inventory/items").param("name", "calc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains("cl-001")));
        mvc.perform(get("/api/inventory/items").param("name", "VINYL"))
                .andExpect(jsonPath("$[*].id", contains("cl-017")));
    }

    @Test
    void noNameMatchReturnsEmptyList() throws Exception { // AC-11
        mvc.perform(get("/api/inventory/items").param("name", "zzz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void likeWildcardsInSearchMatchLiterally() throws Exception {
        mvc.perform(get("/api/inventory/items").param("name", "%"))
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/inventory/items").param("name", "_"))
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
