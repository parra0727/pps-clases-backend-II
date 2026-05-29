package co.edu.cesde.pps.application;

import co.edu.cesde.pps.dto.CategoryDTO;
import co.edu.cesde.pps.dto.ProductDTO;
import co.edu.cesde.pps.service.CategoryService;
import co.edu.cesde.pps.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogApplicationService {

    private final CategoryService categoryService;
    private final ProductService productService;

    public CatalogApplicationService(CategoryService categoryService,
                                      ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    public List<CategoryDTO> getAllCategories() {
        return categoryService.findAllCategories();
    }

    public List<CategoryDTO> getRootCategories() {
        return categoryService.findRootCategories();
    }

    public CategoryDTO getCategoryById(Long id) {
        return categoryService.findById(id);
    }

    public List<CategoryDTO> getSubcategories(Long parentId) {
        return categoryService.findSubcategories(parentId);
    }

    @Transactional
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        return categoryService.createCategory(categoryDTO);
    }

    @Transactional
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        return categoryService.updateCategory(id, categoryDTO);
    }

    @Transactional
    public void deleteCategory(Long id) {
        categoryService.deleteCategory(id);
    }

    public List<ProductDTO> getAllProducts() {
        return productService.findAllProducts();
    }

    public List<ProductDTO> getActiveProducts() {
        return productService.findActiveProducts();
    }

    @Transactional
    public ProductDTO toggleProductActive(Long id, Boolean isActive) {
        return productService.toggleProductActive(id, isActive);
    }

    public ProductDTO getProductById(Long id) {
        return productService.findById(id);
    }

    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        return productService.findByCategory(categoryId);
    }

    public List<ProductDTO> searchProducts(String name) {
        return productService.searchByName(name);
    }

    @Transactional
    public ProductDTO createProduct(ProductDTO productDTO) {
        return productService.createProduct(productDTO);
    }

    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        return productService.updateProduct(id, productDTO);
    }

    @Transactional
    public void deleteProduct(Long id) {
        productService.deleteProduct(id);
    }
}
