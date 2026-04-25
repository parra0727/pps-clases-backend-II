package co.edu.cesde.pps.web.controller;

import co.edu.cesde.pps.application.CatalogApplicationService;
import co.edu.cesde.pps.dto.ProductDTO;
import co.edu.cesde.pps.web.dto.response.ProductResponse;
import co.edu.cesde.pps.web.mapper.WebResponseMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiRoutes.PRODUCTS)
public class ProductController {

    private final CatalogApplicationService catalogService;
    private final WebResponseMapper responseMapper;

    public ProductController(CatalogApplicationService catalogService,
                              WebResponseMapper responseMapper) {
        this.catalogService = catalogService;
        this.responseMapper = responseMapper;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getActiveProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId) {
        List<ProductDTO> products;
        if (search != null && !search.isBlank()) {
            products = catalogService.searchProducts(search);
        } else if (categoryId != null) {
            products = catalogService.getProductsByCategory(categoryId);
        } else {
            products = catalogService.getActiveProducts();
        }
        return ResponseEntity.ok(responseMapper.toProductResponseList(products));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long productId) {
        ProductDTO product = catalogService.getProductById(productId);
        return ResponseEntity.ok(responseMapper.toProductResponse(product));
    }
}
