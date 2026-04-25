package co.edu.cesde.pps.application;

import co.edu.cesde.pps.dto.OrderDTO;
import co.edu.cesde.pps.model.User;
import co.edu.cesde.pps.service.OrderService;
import co.edu.cesde.pps.service.UserSessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderApplicationService {

    private final OrderService orderService;
    private final UserSessionService userSessionService;

    public OrderApplicationService(OrderService orderService,
                                    UserSessionService userSessionService) {
        this.orderService = orderService;
        this.userSessionService = userSessionService;
    }

    @Transactional
    public OrderDTO checkout(String token, Long cartId,
                              Long shippingAddressId, Long billingAddressId) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return orderService.checkout(user.getUserId(), cartId, shippingAddressId, billingAddressId);
    }

    public List<OrderDTO> getMyOrders(String token) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return orderService.findOrdersByUser(user.getUserId());
    }

    public OrderDTO getMyOrderById(String token, Long orderId) {
        User user = userSessionService.requireAuthenticatedUser(token);
        OrderDTO order = orderService.findById(orderId);
        if (!order.getUserId().equals(user.getUserId())) {
            throw new co.edu.cesde.pps.exception.AuthorizationException(
                    "Order does not belong to current user");
        }
        return order;
    }

    public OrderDTO getMyOrderByNumber(String token, String orderNumber) {
        User user = userSessionService.requireAuthenticatedUser(token);
        OrderDTO order = orderService.findByOrderNumber(orderNumber);
        if (!order.getUserId().equals(user.getUserId())) {
            throw new co.edu.cesde.pps.exception.AuthorizationException(
                    "Order does not belong to current user");
        }
        return order;
    }
}
