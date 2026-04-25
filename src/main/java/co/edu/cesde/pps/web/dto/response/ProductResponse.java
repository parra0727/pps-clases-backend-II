package co.edu.cesde.pps.web.dto.response;

import java.math.BigDecimal;

public record ProductResponse(
        Long productId,
        String sku,
        String name,
        String description,
        BigDecimal price,
        Integer stockQty,
        Boolean isActive,
        Long categoryId,
        String categoryName
) {}
