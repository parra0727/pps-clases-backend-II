package co.edu.cesde.pps.application;

import co.edu.cesde.pps.dto.CartDTO;
import co.edu.cesde.pps.enums.CartStatus;
import co.edu.cesde.pps.mapper.CartMapper;
import co.edu.cesde.pps.model.User;
import co.edu.cesde.pps.model.UserSession;
import co.edu.cesde.pps.repository.CartRepository;
import co.edu.cesde.pps.service.CartService;
import co.edu.cesde.pps.service.UserSessionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CartApplicationService {

    private static final Logger log = LoggerFactory.getLogger(CartApplicationService.class);

    private final CartMapper cartMapper;
    private final CartService cartService;
    private final CartRepository cartRepository;
    private final UserSessionService userSessionService;

    public CartApplicationService(CartService cartService,
                                   CartRepository cartRepository,
                                   UserSessionService userSessionService) {
        this.cartMapper = new CartMapper();
        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.userSessionService = userSessionService;
    }

    @Transactional
    public CartDTO getOrCreateGuestCart(String token) {
        log.info("[CartApp] getOrCreateGuestCart - buscando sesión por token");
        UserSession session = userSessionService.requireActiveSession(token);
        log.info("[CartApp] Sesión guest encontrada: sessionId={}", session.getSessionId());

        return cartRepository.findBySession_SessionIdAndStatus(session.getSessionId(), CartStatus.OPEN)
                .map(cart -> {
                    log.info("[CartApp] Carrito guest existente encontrado: cartId={}", cart.getCartId());
                    return cartMapper.toDTO(cart);
                })
                .orElseGet(() -> {
                    log.info("[CartApp] No existe carrito guest. Creando nuevo para sessionId={}", session.getSessionId());
                    CartDTO created = cartService.createCartForGuest(session.getSessionId());
                    log.info("[CartApp] Carrito guest creado: cartId={}", created.getCartId());
                    return created;
                });
    }

    @Transactional
    public CartDTO getOrCreateUserCart(String token) {
        log.info("[CartApp] getOrCreateUserCart - buscando sesión activa");
        UserSession session = userSessionService.requireActiveSession(token);
        log.info("[CartApp] Sesión activa: sessionId={}, isGuest={}", session.getSessionId(), session.isGuestSession());

        log.info("[CartApp] Accediendo a session.getUser() (lazy load)");
        User user = session.getUser();
        log.info("[CartApp] Usuario: {}", user != null ? "userId=" + user.getUserId() : "null (guest)");

        if (user == null) {
            log.info("[CartApp] Sesión de invitado, delegando a getOrCreateGuestCart");
            return getOrCreateGuestCart(token);
        }

        log.info("[CartApp] Buscando carrito OPEN para userId={}", user.getUserId());
        return cartRepository.findByUser_UserIdAndStatus(user.getUserId(), CartStatus.OPEN)
                .map(cart -> {
                    log.info("[CartApp] Carrito existente: cartId={}, items={}", cart.getCartId(), cart.getItems().size());
                    return cartMapper.toDTO(cart);
                })
                .orElseGet(() -> {
                    log.info("[CartApp] No existe carrito. Creando para userId={}, sessionId={}", user.getUserId(), session.getSessionId());
                    CartDTO created = cartService.createCartForUser(user.getUserId(), session.getSessionId());
                    log.info("[CartApp] Carrito creado: cartId={}", created.getCartId());
                    return created;
                });
    }

    @Transactional
    public CartDTO addItem(String token, Long productId, Integer quantity) {
        CartDTO cart = getOrCreateUserCart(token);
        return cartService.addItem(cart.getCartId(), productId, quantity);
    }

    @Transactional
    public CartDTO updateItemQuantity(String token, Long productId, Integer quantity) {
        CartDTO cart = getOrCreateUserCart(token);
        return cartService.updateItemQuantity(cart.getCartId(), productId, quantity);
    }

    @Transactional
    public CartDTO removeItem(String token, Long productId) {
        CartDTO cart = getOrCreateUserCart(token);
        return cartService.removeItem(cart.getCartId(), productId);
    }

    @Transactional
    public CartDTO mergeGuestCart(String token, Long guestCartId) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return cartService.mergeGuestCartToUserCart(guestCartId, user.getUserId());
    }
}
