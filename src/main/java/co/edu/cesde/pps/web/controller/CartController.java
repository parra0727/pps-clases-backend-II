package co.edu.cesde.pps.web.controller;

import co.edu.cesde.pps.application.CartApplicationService;
import co.edu.cesde.pps.dto.CartDTO;
import co.edu.cesde.pps.web.dto.request.AddCartItemRequest;
import co.edu.cesde.pps.web.dto.request.MergeGuestCartRequest;
import co.edu.cesde.pps.web.dto.request.UpdateCartItemQuantityRequest;
import co.edu.cesde.pps.web.dto.response.CartResponse;
import co.edu.cesde.pps.web.mapper.WebResponseMapper;
import co.edu.cesde.pps.web.security.BearerTokenExtractor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.CART)
public class CartController {

    private static final Logger log = LoggerFactory.getLogger(CartController.class);

    private final CartApplicationService cartService;
    private final WebResponseMapper responseMapper;
    private final BearerTokenExtractor tokenExtractor;

    public CartController(CartApplicationService cartService,
                          WebResponseMapper responseMapper,
                          BearerTokenExtractor tokenExtractor) {
        this.cartService = cartService;
        this.responseMapper = responseMapper;
        this.tokenExtractor = tokenExtractor;
    }

    @GetMapping({"", "/me"})
    public ResponseEntity<CartResponse> getCart(HttpServletRequest request) {
        log.info("[CART] GET /cart/me - extrayendo token");
        String token = tokenExtractor.extractOrThrow(request);
        log.info("[CART] Token extraído OK ({}...)", token.substring(0, Math.min(8, token.length())));

        log.info("[CART] Llamando getOrCreateUserCart");
        CartDTO cart = cartService.getOrCreateUserCart(token);
        log.info("[CART] CartDTO recibido: id={}, userId={}, items={}, total={}",
                cart.getCartId(), cart.getUserId(), cart.getItemsCount(), cart.getTotal());

        log.info("[CART] Mapeando a CartResponse");
        CartResponse response = responseMapper.toCartResponse(cart);
        log.info("[CART] Respuesta lista. Retornando 200 OK");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            @Valid @RequestBody AddCartItemRequest body,
            HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        CartDTO cart = cartService.addItem(token, body.productId(), body.quantity());
        return ResponseEntity.ok(responseMapper.toCartResponse(cart));
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponse> updateItemQuantity(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemQuantityRequest body,
            HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        CartDTO cart = cartService.updateItemQuantity(token, productId, body.quantity());
        return ResponseEntity.ok(responseMapper.toCartResponse(cart));
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponse> removeItem(
            @PathVariable Long productId,
            HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        CartDTO cart = cartService.removeItem(token, productId);
        return ResponseEntity.ok(responseMapper.toCartResponse(cart));
    }

    @PostMapping("/merge")
    public ResponseEntity<CartResponse> mergeGuestCart(
            @Valid @RequestBody MergeGuestCartRequest body,
            HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        CartDTO cart = cartService.mergeGuestCart(token, body.guestCartId());
        return ResponseEntity.ok(responseMapper.toCartResponse(cart));
    }
}
