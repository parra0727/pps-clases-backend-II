package co.edu.cesde.pps.web.controller;

import co.edu.cesde.pps.application.CatalogApplicationService;
import co.edu.cesde.pps.dto.CategoryDTO;
import co.edu.cesde.pps.web.dto.response.CategoryResponse;
import co.edu.cesde.pps.web.mapper.WebResponseMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiRoutes.CATEGORIES)
public class CategoryController {

    private final CatalogApplicationService catalogService;
    private final WebResponseMapper responseMapper;

    public CategoryController(CatalogApplicationService catalogService,
                               WebResponseMapper responseMapper) {
        this.catalogService = catalogService;
        this.responseMapper = responseMapper;
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        List<CategoryDTO> categories = catalogService.getAllCategories();
        return ResponseEntity.ok(responseMapper.toCategoryResponseList(categories));
    }

    @GetMapping("/root")
    public ResponseEntity<List<CategoryResponse>> getRootCategories() {
        List<CategoryDTO> categories = catalogService.getRootCategories();
        return ResponseEntity.ok(responseMapper.toCategoryResponseList(categories));
    }

    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long categoryId) {
        CategoryDTO category = catalogService.getCategoryById(categoryId);
        return ResponseEntity.ok(responseMapper.toCategoryResponse(category));
    }

    @GetMapping("/{categoryId}/subcategories")
    public ResponseEntity<List<CategoryResponse>> getSubcategories(@PathVariable Long categoryId) {
        List<CategoryDTO> categories = catalogService.getSubcategories(categoryId);
        return ResponseEntity.ok(responseMapper.toCategoryResponseList(categories));
    }
}
