package co.edu.cesde.pps.web.dto.response;

import java.math.BigDecimal;

public record ProductResponse(
        @com.fasterxml.jackson.annotation.JsonProperty("id") Long productId,
        String sku,
        String name,
        String description,
        BigDecimal price,
        Integer stockQty,
        Boolean isActive,
        Long categoryId,
        String categoryName,
        String image
) {}
