package com.campusloop.order.domain;

import com.campusloop.order.api.OrderRequest;
import com.campusloop.order.inventory.InventoryClient;
import com.campusloop.order.inventory.InventoryItem;
import com.campusloop.order.inventory.InventoryUnavailableException;
import com.campusloop.order.inventory.ItemNotFoundException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import static com.campusloop.order.TestOrders.line;
import static com.campusloop.order.TestOrders.order;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Steps 4-5 with inventory and the transaction mocked (AC-14, AC-15, AC-16b, AC-19). */
class OrderServiceTest {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();

    private final InventoryClient inventory = mock(InventoryClient.class);
    private final OrderPlacementService placement = mock(OrderPlacementService.class);
    private final OrderService service = new OrderService(
            new OrderValidator(FACTORY.getValidator(), Clock.systemUTC()), inventory, placement);

    @AfterAll
    static void close() {
        FACTORY.close();
    }

    private static InventoryItem item(String id, String price, int stock) {
        return new InventoryItem(id, "Item " + id, new BigDecimal(price), stock);
    }

    @SuppressWarnings("unchecked")
    private List<PricedLine> placedLines(BigDecimal expectedTotal) {
        ArgumentCaptor<List<PricedLine>> lines = ArgumentCaptor.forClass(List.class);
        verify(placement).place(any(OrderRequest.class), lines.capture(), org.mockito.ArgumentMatchers.eq(expectedTotal));
        return lines.getValue();
    }

    @Test
    void pricesFromInventoryAndTotalsTheLines() { // AC-15
        when(inventory.getItem("cl-001")).thenReturn(item("cl-001", "45.00", 3));
        when(inventory.getItem("cl-020")).thenReturn(item("cl-020", "15.00", 4));

        service.place(order(line("cl-001", 2), line("cl-020", 3)));

        assertThat(placedLines(new BigDecimal("135.00"))).containsExactly(
                PricedLine.of("cl-001", "Item cl-001", new BigDecimal("45.00"), 2),
                PricedLine.of("cl-020", "Item cl-020", new BigDecimal("15.00"), 3));
    }

    @Test
    void listsEveryShortLineAndPlacesNothing() { // AC-19 (availability check)
        when(inventory.getItem("cl-001")).thenReturn(item("cl-001", "45.00", 1));
        when(inventory.getItem("cl-002")).thenReturn(item("cl-002", "22.00", 1));
        when(inventory.getItem("cl-020")).thenReturn(item("cl-020", "15.00", 4));

        assertThatThrownBy(() -> service.place(order(line("cl-001", 2), line("cl-002", 3), line("cl-020", 1))))
                .isInstanceOfSatisfying(InsufficientStockException.class, e -> assertThat(e.shortages())
                        .containsExactly(new Shortage("cl-001", 2, 1), new Shortage("cl-002", 3, 1)));
        verify(placement, never()).place(any(), anyList(), any());
    }

    @Test
    void unknownItemPlacesNothing() { // AC-14
        when(inventory.getItem("cl-999")).thenThrow(new ItemNotFoundException("cl-999"));
        assertThatThrownBy(() -> service.place(order(line("cl-999", 1)))).isInstanceOf(ItemNotFoundException.class);
        verify(placement, never()).place(any(), anyList(), any());
    }

    @Test
    void inventoryOutagePlacesNothing() {
        when(inventory.getItem("cl-001")).thenThrow(new InventoryUnavailableException("down", null));
        assertThatThrownBy(() -> service.place(order(line("cl-001", 1)))).isInstanceOf(InventoryUnavailableException.class);
        verify(placement, never()).place(any(), anyList(), any());
    }

    @Test
    void linesResolvingToOneItemBecomeOneLine() { // AC-16b, second layer
        when(inventory.getItem("alias-a")).thenReturn(item("cl-001", "45.00", 3));
        when(inventory.getItem("alias-b")).thenReturn(item("cl-001", "45.00", 3));

        service.place(order(line("alias-a", 1), line("alias-b", 2)));

        assertThat(placedLines(new BigDecimal("135.00")))
                .containsExactly(PricedLine.of("cl-001", "Item cl-001", new BigDecimal("45.00"), 3));
    }

    @Test
    void limitIsRecheckedAfterMergingByInventoryId() { // AC-16b, second layer
        when(inventory.getItem("alias-a")).thenReturn(item("cl-020", "15.00", 500));
        when(inventory.getItem("alias-b")).thenReturn(item("cl-020", "15.00", 500));

        assertThatThrownBy(() -> service.place(order(line("alias-a", 60), line("alias-b", 60))))
                .isInstanceOfSatisfying(InvalidOrderException.class, e -> assertThat(e.fieldErrors())
                        .containsEntry("items", "At most 99 units per item (cl-020 has 120)."));
        verify(placement, never()).place(any(), anyList(), any());
    }
}
