package co.edu.cesde.pps.service;

import co.edu.cesde.pps.dto.ProductDTO;
import co.edu.cesde.pps.exception.DuplicateEntityException;
import co.edu.cesde.pps.exception.EntityNotFoundException;
import co.edu.cesde.pps.exception.InsufficientStockException;
import co.edu.cesde.pps.exception.ProductHasDependenciesException;
import co.edu.cesde.pps.mapper.ProductMapper;
import co.edu.cesde.pps.model.Category;
import co.edu.cesde.pps.model.Product;
import co.edu.cesde.pps.repository.OrderRepository;
import co.edu.cesde.pps.repository.ProductRepository;
import co.edu.cesde.pps.util.CalculationUtils;
import co.edu.cesde.pps.util.ValidationUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductMapper productMapper;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository,
                          OrderRepository orderRepository,
                          CategoryService categoryService) {
        this.productMapper = new ProductMapper();
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public ProductDTO createProduct(ProductDTO productDTO) {
        ValidationUtils.validateNotBlank(productDTO.getName(), "name");
        ValidationUtils.validateNonNegative(productDTO.getPrice(), "price");
        ValidationUtils.validateNonNegative(BigDecimal.valueOf(productDTO.getStockQty()), "stockQty");

        String sku = productDTO.getSku();
        if (sku == null || sku.isBlank()) {
            do {
                sku = "SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            } while (existsBySku(sku));
            productDTO.setSku(sku);
        } else if (existsBySku(sku)) {
            throw new DuplicateEntityException("Product", "sku", sku);
        }

        Category category = categoryService.findCategoryEntityOrThrow(productDTO.getCategoryId());

        Product product = productMapper.toEntity(productDTO);
        product.setCategory(category);
        product.setCreatedAt(LocalDateTime.now());

        product = productRepository.save(product);
        return productMapper.toDTO(product);
    }

    @Transactional
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {
        Product product = findProductEntityOrThrow(productId);

        String newSku = productDTO.getSku();
        if (newSku == null || newSku.isBlank()) {
            productDTO.setSku(product.getSku());
        } else if (!product.getSku().equalsIgnoreCase(newSku) && existsBySku(newSku)) {
            throw new DuplicateEntityException("Product", "sku", newSku);
        }

        ValidationUtils.validateNotBlank(productDTO.getName(), "name");
        ValidationUtils.validateNonNegative(productDTO.getPrice(), "price");
        ValidationUtils.validateNonNegative(BigDecimal.valueOf(productDTO.getStockQty()), "stockQty");

        product.setSku(productDTO.getSku());
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setStockQty(productDTO.getStockQty());
        product.setIsActive(productDTO.getIsActive());
        product.setImageUrl(productDTO.getImage());

        if (productDTO.getCategoryId() != null &&
                !productDTO.getCategoryId().equals(product.getCategory().getCategoryId())) {
            Category newCategory = categoryService.findCategoryEntityOrThrow(productDTO.getCategoryId());
            product.setCategory(newCategory);
        }

        product = productRepository.save(product);
        return productMapper.toDTO(product);
    }

    @Transactional
    public ProductDTO toggleProductActive(Long productId, Boolean isActive) {
        Product product = findProductEntityOrThrow(productId);
        product.setIsActive(isActive);
        product = productRepository.save(product);
        return productMapper.toDTO(product);
    }

    @Transactional
    public void deleteProduct(Long productId) {
        Product product = findProductEntityOrThrow(productId);
        if (orderRepository.existsByItems_Product_ProductId(productId)) {
            throw new ProductHasDependenciesException(productId);
        }
        productRepository.delete(product);
    }

    public ProductDTO findById(Long productId) {
        return productMapper.toDTO(findProductEntityOrThrow(productId));
    }

    public ProductDTO findBySku(String sku) {
        Product product = productRepository.findBySkuIgnoreCase(sku)
                .orElseThrow(() -> new EntityNotFoundException("Product with SKU: " + sku));
        return productMapper.toDTO(product);
    }

    public List<ProductDTO> findAllProducts() {
        return productMapper.toDTOList(productRepository.findAll());
    }

    public List<ProductDTO> findActiveProducts() {
        return productMapper.toDTOList(productRepository.findByIsActiveTrue());
    }

    public List<ProductDTO> findByCategory(Long categoryId) {
        categoryService.findCategoryEntityOrThrow(categoryId);
        return productMapper.toDTOList(productRepository.findByCategory_CategoryId(categoryId));
    }

    public List<ProductDTO> searchByName(String name) {
        return productMapper.toDTOList(productRepository.findByNameContainingIgnoreCase(name));
    }

    public boolean checkAvailability(Long productId, Integer quantity) {
        Product product = findProductEntityOrThrow(productId);
        return product.getIsActive() && CalculationUtils.hasEnoughStock(product.getStockQty(), quantity);
    }

    public boolean hasEnoughStock(Long productId, Integer quantity) {
        Product product = findProductEntityOrThrow(productId);
        return CalculationUtils.hasEnoughStock(product.getStockQty(), quantity);
    }

    @Transactional
    public void updateStock(Long productId, Integer newStock) {
        Product product = findProductEntityOrThrow(productId);
        ValidationUtils.validateNonNegative(BigDecimal.valueOf(newStock), "stock");
        product.setStockQty(newStock);
        productRepository.save(product);
    }

    @Transactional
    public void decreaseStock(Long productId, Integer quantity) {
        Product product = findProductEntityOrThrow(productId);
        if (!CalculationUtils.hasEnoughStock(product.getStockQty(), quantity)) {
            throw new InsufficientStockException(productId, product.getSku(),
                    quantity, product.getStockQty());
        }
        product.setStockQty(CalculationUtils.calculateNewStock(product.getStockQty(), quantity));
        productRepository.save(product);
    }

    @Transactional
    public void increaseStock(Long productId, Integer quantity) {
        Product product = findProductEntityOrThrow(productId);
        ValidationUtils.validatePositive(quantity, "quantity");
        product.setStockQty(product.getStockQty() + quantity);
        productRepository.save(product);
    }

    public boolean existsBySku(String sku) {
        return productRepository.existsBySkuIgnoreCase(sku);
    }

    public Product findProductEntityOrThrow(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product", productId));
    }
}
