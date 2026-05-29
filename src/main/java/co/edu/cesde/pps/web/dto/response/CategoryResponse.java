package co.edu.cesde.pps.web.dto.response;

public record CategoryResponse(
        @com.fasterxml.jackson.annotation.JsonProperty("id") Long categoryId,
        String name,
        String slug,
        Long parentId,
        String parentName
) {}
