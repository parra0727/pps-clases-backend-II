package co.edu.cesde.pps.web.dto.response;

public record CategoryResponse(
        Long categoryId,
        String name,
        String slug,
        Long parentId,
        String parentName
) {}
