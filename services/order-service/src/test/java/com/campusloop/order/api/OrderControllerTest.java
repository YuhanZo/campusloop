package com.campusloop.order.api;

import com.campusloop.order.TestOrders;
import com.campusloop.order.domain.InsufficientStockException;
import com.campusloop.order.domain.OrderService;
import com.campusloop.order.domain.Shortage;
import com.campusloop.order.inventory.InventoryUnavailableException;
import com.campusloop.order.inventory.ItemNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** HTTP contract of POST /api/orders and the error body, with OrderService mocked. */
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    OrderService orders;

    private ResultActions postOrder(String body) throws Exception {
        return mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static void emptyDetails(ResultActions result) throws Exception {
        result.andExpect(jsonPath("$.details").isMap()).andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void createdReturnsConfirmation() throws Exception { // AC-12
        when(orders.place(any())).thenReturn(new OrderConfirmation("CL-000042", new BigDecimal("45.00"),
                List.of(new OrderConfirmation.Line("cl-001", "Calculator", new BigDecimal("45.00"), 1, new BigDecimal("45.00")))));
        postOrder(TestOrders.json("[{\"itemId\":\"cl-001\",\"quantity\":1}]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.confirmationNumber").value("CL-000042"))
                .andExpect(jsonPath("$.total").value(45.00))
                .andExpect(jsonPath("$.lines[0].lineTotal").value(45.00));
    }

    @Test
    void shortageIs409WithEveryShortLine() throws Exception { // AC-19
        when(orders.place(any())).thenThrow(new InsufficientStockException(List.of(new Shortage("cl-002", 2, 1))));
        postOrder(TestOrders.json("[]"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INSUFFICIENT_STOCK"))
                .andExpect(jsonPath("$.details.shortages[0].itemId").value("cl-002"))
                .andExpect(jsonPath("$.details.shortages[0].requested").value(2))
                .andExpect(jsonPath("$.details.shortages[0].available").value(1));
    }

    @Test
    void unknownItemIs404() throws Exception { // AC-14
        when(orders.place(any())).thenThrow(new ItemNotFoundException("cl-999"));
        emptyDetails(postOrder(TestOrders.json("[]"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ITEM_NOT_FOUND")));
    }

    @Test
    void inventoryOutageIs502() throws Exception {
        when(orders.place(any())).thenThrow(new InventoryUnavailableException("down", null));
        emptyDetails(postOrder(TestOrders.json("[]"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("INVENTORY_UNAVAILABLE")));
    }

    @Test
    void unexpectedErrorHidesInternals() throws Exception {
        when(orders.place(any())).thenThrow(new IllegalStateException("SQL secret detail"));
        emptyDetails(postOrder(TestOrders.json("[]"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Something went wrong. Please try again.")));
    }

    @Test
    void malformedJsonIs400() throws Exception {
        emptyDetails(postOrder("{\"customer\":")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED")));
    }

    @Test
    void nonIntegerQuantitiesAre400OnTheField() throws Exception { // AC-13
        for (String quantity : List.of("1.9", "2.0", "\"2\"")) {
            postOrder(TestOrders.json("[{\"itemId\":\"cl-001\",\"quantity\":" + quantity + "}]"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.details['items[0].quantity']").value("Must be a whole number."));
        }
    }

    @Test
    void unknownPathAndWrongMethodUseErrorBody() throws Exception {
        emptyDetails(mvc.perform(get("/api/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND")));
        emptyDetails(mvc.perform(get("/api/orders"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "POST"))
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED")));
    }
}
