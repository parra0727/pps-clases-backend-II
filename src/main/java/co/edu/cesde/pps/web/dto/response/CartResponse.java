package co.edu.cesde.pps.web.dto.response;

import co.edu.cesde.pps.enums.CartStatus;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        @com.fasterxml.jackson.annotation.JsonProperty("id") Long cartId,
        Long sessionId,
        Long userId,
        CartStatus status,
        List<CartItemResponse> items,
        BigDecimal total
) {}
