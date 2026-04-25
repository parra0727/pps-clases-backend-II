package co.edu.cesde.pps.web.dto.response;

import java.math.BigDecimal;

public record CartSummaryResponse(
        Long cartId,
        Integer itemCount,
        BigDecimal total
) {}
