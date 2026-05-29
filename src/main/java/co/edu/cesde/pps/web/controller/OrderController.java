package co.edu.cesde.pps.web.controller;

import co.edu.cesde.pps.application.OrderApplicationService;
import co.edu.cesde.pps.dto.OrderDTO;
import co.edu.cesde.pps.web.dto.request.CheckoutRequest;
import co.edu.cesde.pps.web.dto.response.OrderResponse;
import co.edu.cesde.pps.web.mapper.WebResponseMapper;
import co.edu.cesde.pps.web.security.BearerTokenExtractor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiRoutes.ORDERS)
public class OrderController {

    private final OrderApplicationService orderService;
    private final WebResponseMapper responseMapper;
    private final BearerTokenExtractor tokenExtractor;

    public OrderController(OrderApplicationService orderService,
                           WebResponseMapper responseMapper,
                           BearerTokenExtractor tokenExtractor) {
        this.orderService = orderService;
        this.responseMapper = responseMapper;
        this.tokenExtractor = tokenExtractor;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(
            @Valid @RequestBody CheckoutRequest body,
            HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        OrderDTO order = orderService.checkout(
                token, body.cartId(), body.shippingAddressId(), body.billingAddressId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(responseMapper.toOrderResponse(order));
    }

    @GetMapping("/me")
    public ResponseEntity<List<OrderResponse>> getMyOrders(HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        List<OrderDTO> orders = orderService.getMyOrders(token);
        return ResponseEntity.ok(responseMapper.toOrderResponseList(orders));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getMyOrderById(
            @PathVariable Long orderId, HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        OrderDTO order = orderService.getMyOrderById(token, orderId);
        return ResponseEntity.ok(responseMapper.toOrderResponse(order));
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<OrderResponse> getMyOrderByNumber(
            @PathVariable String orderNumber, HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        OrderDTO order = orderService.getMyOrderByNumber(token, orderNumber);
        return ResponseEntity.ok(responseMapper.toOrderResponse(order));
    }
}
