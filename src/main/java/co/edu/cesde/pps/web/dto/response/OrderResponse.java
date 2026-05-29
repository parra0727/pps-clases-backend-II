package co.edu.cesde.pps.web.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        @com.fasterxml.jackson.annotation.JsonProperty("id") Long orderId,
        String orderNumber,
        @com.fasterxml.jackson.annotation.JsonProperty("status") String orderStatus,
        AddressResponse shippingAddress,
        AddressResponse billingAddress,
        List<OrderItemResponse> items,
        OrderTotalsResponse totals,
        LocalDateTime createdAt
) {}
