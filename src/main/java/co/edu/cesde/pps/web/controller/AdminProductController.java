package co.edu.cesde.pps.web.controller;

import co.edu.cesde.pps.application.CatalogApplicationService;
import co.edu.cesde.pps.dto.CategoryDTO;
import co.edu.cesde.pps.dto.ProductDTO;
import co.edu.cesde.pps.web.dto.request.CategoryUpsertRequest;
import co.edu.cesde.pps.web.dto.request.ProductUpsertRequest;
import co.edu.cesde.pps.web.dto.request.ToggleActiveRequest;
import co.edu.cesde.pps.web.dto.response.CategoryResponse;
import co.edu.cesde.pps.web.dto.response.ProductResponse;
import java.util.List;
import co.edu.cesde.pps.web.mapper.WebRequestMapper;
import co.edu.cesde.pps.web.mapper.WebResponseMapper;
import co.edu.cesde.pps.web.security.AdminAccessGuard;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.ADMIN_PRODUCTS)
public class AdminProductController {

    private final CatalogApplicationService catalogService;
    private final WebRequestMapper requestMapper;
    private final WebResponseMapper responseMapper;
    private final AdminAccessGuard adminAccessGuard;

    public AdminProductController(CatalogApplicationService catalogService,
                                   WebRequestMapper requestMapper,
                                   WebResponseMapper responseMapper,
                                   AdminAccessGuard adminAccessGuard) {
        this.catalogService = catalogService;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.adminAccessGuard = adminAccessGuard;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        List<ProductDTO> products = catalogService.getAllProducts();
        return ResponseEntity.ok(responseMapper.toProductResponseList(products));
    }

    @PatchMapping("/{productId}")
    public ResponseEntity<ProductResponse> toggleProductActive(
            @PathVariable Long productId,
            @Valid @RequestBody ToggleActiveRequest body,
            HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        ProductDTO product = catalogService.toggleProductActive(productId, body.isActive());
        return ResponseEntity.ok(responseMapper.toProductResponse(product));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductUpsertRequest body,
            HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        ProductDTO dto = requestMapper.toProductDTO(body);
        ProductDTO product = catalogService.createProduct(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toProductResponse(product));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductUpsertRequest body,
            HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        ProductDTO dto = requestMapper.toProductDTO(body);
        ProductDTO product = catalogService.updateProduct(productId, dto);
        return ResponseEntity.ok(responseMapper.toProductResponse(product));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long productId,
            HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        catalogService.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CategoryUpsertRequest body,
            HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        CategoryDTO dto = requestMapper.toCategoryDTO(body);
        CategoryDTO category = catalogService.createCategory(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toCategoryResponse(category));
    }

    @PutMapping("/categories/{categoryId}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryUpsertRequest body,
            HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        CategoryDTO dto = requestMapper.toCategoryDTO(body);
        CategoryDTO category = catalogService.updateCategory(categoryId, dto);
        return ResponseEntity.ok(responseMapper.toCategoryResponse(category));
    }

    @DeleteMapping("/categories/{categoryId}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long categoryId,
            HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        catalogService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }
}
