package co.edu.cesde.pps.application;

import co.edu.cesde.pps.dto.CartDTO;
import co.edu.cesde.pps.enums.CartStatus;
import co.edu.cesde.pps.mapper.CartMapper;
import co.edu.cesde.pps.model.User;
import co.edu.cesde.pps.model.UserSession;
import co.edu.cesde.pps.repository.CartRepository;
import co.edu.cesde.pps.service.CartService;
import co.edu.cesde.pps.service.UserSessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CartApplicationService {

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
        UserSession session = userSessionService.requireActiveSession(token);
        return cartRepository.findBySession_SessionIdAndStatus(session.getSessionId(), CartStatus.OPEN)
                .map(cartMapper::toDTO)
                .orElseGet(() -> cartService.createCartForGuest(session.getSessionId()));
    }

    @Transactional
    public CartDTO getOrCreateUserCart(String token) {
        UserSession session = userSessionService.requireActiveSession(token);
        User user = session.getUser();
        if (user == null) {
            return getOrCreateGuestCart(token);
        }
        return cartRepository.findByUser_UserIdAndStatus(user.getUserId(), CartStatus.OPEN)
                .map(cartMapper::toDTO)
                .orElseGet(() -> cartService.createCartForUser(user.getUserId(), session.getSessionId()));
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
