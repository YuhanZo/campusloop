package com.campusloop.order.domain;

import com.campusloop.order.TestOrders;
import com.campusloop.order.api.OrderConfirmation;
import com.campusloop.order.data.NewOrder;
import com.campusloop.order.data.OrderMapper;
import com.campusloop.order.payment.MockPaymentGateway;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.math.BigDecimal;
import java.util.List;

import static com.campusloop.order.TestOrders.line;
import static com.campusloop.order.TestOrders.order;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Step 6 with the database mocked: deduction order, failure path, what gets written. */
class OrderPlacementServiceTest {

    private final OrderMapper mapper = mock(OrderMapper.class);
    private final MockPaymentGateway payments = mock(MockPaymentGateway.class);
    private final OrderPlacementService placement = new OrderPlacementService(mapper, payments);

    private static final PricedLine BIKE = PricedLine.of("cl-019", "Bike", new BigDecimal("120.00"), 1);
    private static final PricedLine CALC = PricedLine.of("cl-001", "Calculator", new BigDecimal("45.00"), 2);

    @Test
    void deductsInAscendingIdOrderWhateverTheInputOrder() { // AC-20b: same lock order for every order
        when(mapper.deductStock(anyString(), anyInt())).thenReturn(1);
        when(payments.charge(any(), any())).thenReturn("PAY-x");

        placement.place(order(line("cl-019", 1), line("cl-001", 2)), List.of(BIKE, CALC), new BigDecimal("210.00"));

        InOrder inOrder = inOrder(mapper);
        inOrder.verify(mapper).deductStock("cl-001", 2);
        inOrder.verify(mapper).deductStock("cl-019", 1);
    }

    @Test
    void writesOrderThenConfirmationLinesAndAddress() { // AC-18
        when(mapper.deductStock(anyString(), anyInt())).thenReturn(1);
        when(payments.charge(any(), any())).thenReturn("PAY-123");
        doAnswer(call -> {
            call.<NewOrder>getArgument(0).setId(42);
            return null;
        }).when(mapper).insertOrder(any());

        OrderConfirmation confirmation = placement.place(order(line("cl-001", 2)), List.of(CALC), new BigDecimal("90.00"));

        assertThat(confirmation.confirmationNumber()).isEqualTo("CL-000042");
        assertThat(confirmation.total()).isEqualByComparingTo("90.00");
        verify(mapper).setConfirmationNumber(42, "CL-000042");
        verify(mapper).insertLine(42, CALC);
        verify(mapper).insertShipping(42, TestOrders.shipping());
    }

    @Test
    void failedDeductionReportsCurrentStockAndWritesNothing() { // AC-19b, AC-20
        when(mapper.deductStock("cl-001", 2)).thenReturn(1);
        when(mapper.deductStock("cl-019", 1)).thenReturn(0);
        when(mapper.lockAvailableQuantity("cl-019")).thenReturn(0);

        assertThatThrownBy(() -> placement.place(order(line("cl-019", 1), line("cl-001", 2)),
                List.of(BIKE, CALC), new BigDecimal("210.00")))
                .isInstanceOfSatisfying(InsufficientStockException.class,
                        e -> assertThat(e.shortages()).containsExactly(new Shortage("cl-019", 1, 0)));
        verify(payments, never()).charge(any(), any());
        verify(mapper, never()).insertOrder(any());
        verify(mapper, never()).insertLine(anyLong(), any());
    }
}
