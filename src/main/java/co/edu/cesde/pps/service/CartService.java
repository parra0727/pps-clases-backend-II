package co.edu.cesde.pps.service;

import co.edu.cesde.pps.dto.CartDTO;
import co.edu.cesde.pps.enums.CartStatus;
import co.edu.cesde.pps.exception.CartMergeException;
import co.edu.cesde.pps.exception.EntityNotFoundException;
import co.edu.cesde.pps.exception.InsufficientStockException;
import co.edu.cesde.pps.exception.InvalidCartStateException;
import co.edu.cesde.pps.exception.ValidationException;
import co.edu.cesde.pps.mapper.CartMapper;
import co.edu.cesde.pps.model.*;
import co.edu.cesde.pps.repository.CartRepository;
import co.edu.cesde.pps.util.CalculationUtils;
import co.edu.cesde.pps.util.ValidationUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

@Service
@Transactional(readOnly = true)
public class CartService {

    private final CartMapper cartMapper;
    private final CartRepository cartRepository;
    private final UserService userService;
    private final UserSessionService userSessionService;
    private final ProductService productService;

    public CartService(CartRepository cartRepository,
                       UserService userService,
                       UserSessionService userSessionService,
                       ProductService productService) {
        this.cartMapper = new CartMapper();
        this.cartRepository = cartRepository;
        this.userService = userService;
        this.userSessionService = userSessionService;
        this.productService = productService;
    }

    @Transactional
    public CartDTO createCartForGuest(Long sessionId) {
        UserSession session = userSessionService.findByIdOrThrow(sessionId);
        Cart cart = Cart.builder()
                .user(null)
                .session(session)
                .status(CartStatus.OPEN)
                .build();
        cart = cartRepository.save(cart);
        return cartMapper.toDTO(cart);
    }

    @Transactional
    public CartDTO createCartForUser(Long userId, Long sessionId) {
        User user = userService.findUserEntityOrThrow(userId);
        UserSession session = userSessionService.findByIdOrThrow(sessionId);
        Cart cart = Cart.builder()
                .user(user)
                .session(session)
                .status(CartStatus.OPEN)
                .build();
        cart = cartRepository.save(cart);
        return cartMapper.toDTO(cart);
    }

    public CartDTO findById(Long cartId) {
        return cartMapper.toDTO(findCartEntityOrThrow(cartId));
    }

    @Transactional
    public CartDTO addItem(Long cartId, Long productId, Integer quantity) {
        ValidationUtils.validatePositive(quantity, "quantity");
        Cart cart = findCartEntityOrThrow(cartId);

        if (cart.getStatus() != CartStatus.OPEN) {
            throw new InvalidCartStateException(cartId, cart.getStatus(), CartStatus.OPEN, "add item");
        }

        Product product = productService.findProductEntityOrThrow(productId);

        if (!product.getIsActive()) {
            throw new ValidationException("Product '" + product.getName() + "' is not active");
        }

        if (!CalculationUtils.hasEnoughStock(product.getStockQty(), quantity)) {
            throw new InsufficientStockException(productId, product.getSku(),
                    quantity, product.getStockQty());
        }

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getProductId().equals(productId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            int newQuantity = existingItem.getQuantity() + quantity;
            if (!CalculationUtils.hasEnoughStock(product.getStockQty(), newQuantity)) {
                throw new InsufficientStockException(productId, product.getSku(),
                        newQuantity, product.getStockQty());
            }
            existingItem.setQuantity(newQuantity);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(quantity)
                    .unitPrice(product.getPrice())
                    .addedAt(LocalDateTime.now())
                    .build();
            cart.getItems().add(newItem);
        }

        cart.setUpdatedAt(LocalDateTime.now());
        cart = cartRepository.save(cart);
        return cartMapper.toDTO(cart);
    }

    @Transactional
    public CartDTO updateItemQuantity(Long cartId, Long productId, Integer quantity) {
        ValidationUtils.validatePositive(quantity, "quantity");
        Cart cart = findCartEntityOrThrow(cartId);

        if (cart.getStatus() != CartStatus.OPEN) {
            throw new InvalidCartStateException(cartId, cart.getStatus(), CartStatus.OPEN, "update item");
        }

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("CartItem for product " + productId));

        Product product = item.getProduct();
        if (!CalculationUtils.hasEnoughStock(product.getStockQty(), quantity)) {
            throw new InsufficientStockException(productId, product.getSku(),
                    quantity, product.getStockQty());
        }

        item.setQuantity(quantity);
        cart.setUpdatedAt(LocalDateTime.now());
        cart = cartRepository.save(cart);
        return cartMapper.toDTO(cart);
    }

    @Transactional
    public CartDTO removeItem(Long cartId, Long productId) {
        Cart cart = findCartEntityOrThrow(cartId);

        if (cart.getStatus() != CartStatus.OPEN) {
            throw new InvalidCartStateException(cartId, cart.getStatus(), CartStatus.OPEN, "remove item");
        }

        cart.getItems().removeIf(item -> item.getProduct().getProductId().equals(productId));
        cart.setUpdatedAt(LocalDateTime.now());
        cart = cartRepository.save(cart);
        return cartMapper.toDTO(cart);
    }

    @Transactional
    public CartDTO mergeGuestCartToUserCart(Long guestCartId, Long userId) {
        Cart guestCart = findCartEntityOrThrow(guestCartId);
        Cart userCart = findOrCreateOpenCartForUser(userId, guestCart.getSession().getSessionId());

        if (guestCart.getStatus() != CartStatus.OPEN) {
            throw new InvalidCartStateException(guestCartId,
                    guestCart.getStatus(), CartStatus.OPEN, "merge");
        }

        if (userCart.getStatus() != CartStatus.OPEN) {
            throw new InvalidCartStateException(userCart.getCartId(),
                    userCart.getStatus(), CartStatus.OPEN, "merge");
        }

        if (guestCart.getUser() != null) {
            throw new CartMergeException(guestCartId, userCart.getCartId(),
                    "Guest cart already has a user assigned");
        }

        for (CartItem guestItem : new ArrayList<>(guestCart.getItems())) {
            Product product = guestItem.getProduct();
            Integer guestQuantity = guestItem.getQuantity();

            CartItem userItem = userCart.getItems().stream()
                    .filter(item -> item.getProduct().getProductId().equals(product.getProductId()))
                    .findFirst()
                    .orElse(null);

            if (userItem != null) {
                int totalQuantity = userItem.getQuantity() + guestQuantity;
                if (!CalculationUtils.hasEnoughStock(product.getStockQty(), totalQuantity)) {
                    throw new InsufficientStockException(product.getProductId(),
                            product.getSku(), totalQuantity, product.getStockQty());
                }
                userItem.setQuantity(totalQuantity);
                if (guestItem.getAddedAt().isAfter(userItem.getAddedAt())) {
                    userItem.setUnitPrice(guestItem.getUnitPrice());
                }
            } else {
                if (!CalculationUtils.hasEnoughStock(product.getStockQty(), guestQuantity)) {
                    throw new InsufficientStockException(product.getProductId(),
                            product.getSku(), guestQuantity, product.getStockQty());
                }
                CartItem newItem = CartItem.builder()
                        .cart(userCart)
                        .product(product)
                        .quantity(guestQuantity)
                        .unitPrice(guestItem.getUnitPrice())
                        .addedAt(guestItem.getAddedAt())
                        .build();
                userCart.getItems().add(newItem);
            }
        }

        guestCart.setStatus(CartStatus.ABANDONED);
        guestCart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(guestCart);

        userCart.setUpdatedAt(LocalDateTime.now());
        userCart = cartRepository.save(userCart);
        return cartMapper.toDTO(userCart);
    }

    public BigDecimal calculateCartTotal(Long cartId) {
        return findCartEntityOrThrow(cartId).calculateTotal();
    }

    public Cart findCartEntityOrThrow(Long cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new EntityNotFoundException("Cart", cartId));
    }

    private Cart findOrCreateOpenCartForUser(Long userId, Long sessionId) {
        return cartRepository.findByUser_UserIdAndStatus(userId, CartStatus.OPEN)
                .orElseGet(() -> {
                    User user = userService.findUserEntityOrThrow(userId);
                    UserSession session = userSessionService.findByIdOrThrow(sessionId);
                    Cart newCart = Cart.builder()
                            .user(user)
                            .session(session)
                            .status(CartStatus.OPEN)
                            .build();
                    return cartRepository.save(newCart);
                });
    }
}
