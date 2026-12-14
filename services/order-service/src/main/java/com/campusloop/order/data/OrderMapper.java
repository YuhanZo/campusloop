package com.campusloop.order.data;

import com.campusloop.order.api.OrderRequest;
import com.campusloop.order.domain.PricedLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** SQL lives in mapper/OrderMapper.xml. Every call runs inside the order transaction. */
@Mapper
public interface OrderMapper {

    /** Returns 1 if stock was deducted, 0 if stock is insufficient. */
    int deductStock(@Param("itemId") String itemId, @Param("quantity") int quantity);

    Integer lockAvailableQuantity(@Param("itemId") String itemId);

    void insertOrder(NewOrder order);

    void setConfirmationNumber(@Param("id") long id, @Param("confirmationNumber") String confirmationNumber);

    void insertLine(@Param("orderId") long orderId, @Param("line") PricedLine line);

    void insertShipping(@Param("orderId") long orderId, @Param("shipping") OrderRequest.Shipping shipping);
}
