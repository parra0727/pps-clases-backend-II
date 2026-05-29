package co.edu.cesde.pps.web.mapper;

import co.edu.cesde.pps.dto.*;
import co.edu.cesde.pps.model.UserSession;
import co.edu.cesde.pps.web.dto.response.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WebResponseMapper {

    public UserResponse toUserResponse(UserDTO dto) {
        return new UserResponse(
                dto.getUserId(),  // maps to record field `id`
                dto.getEmail(),
                dto.getFirstName(),
                dto.getLastName(),
                dto.getPhone(),
                dto.getStatus() != null ? dto.getStatus().name() : null,
                dto.getRoleName()
        );
    }

    public AuthSessionResponse toAuthSessionResponse(UserSession session) {
        var user = session.getUser();
        return new AuthSessionResponse(
                session.getSessionToken(),
                user != null ? user.getUserId() : null,
                user != null ? user.getEmail() : null,
                user != null ? user.getFirstName() : null,
                user != null ? user.getLastName() : null,
                user != null && user.getRole() != null ? user.getRole().getName() : null,
                session.getExpiresAt()
        );
    }

    public AddressResponse toAddressResponse(AddressDTO dto) {
        return new AddressResponse(
                dto.getAddressId(),
                dto.getType(),
                dto.getLine1(),
                dto.getLine2(),
                dto.getCity(),
                dto.getState(),
                dto.getCountry(),
                dto.getPostalCode(),
                dto.getIsDefault()
        );
    }

    public List<AddressResponse> toAddressResponseList(List<AddressDTO> dtos) {
        return dtos.stream().map(this::toAddressResponse).toList();
    }

    public CategoryResponse toCategoryResponse(CategoryDTO dto) {
        return new CategoryResponse(
                dto.getCategoryId(),
                dto.getName(),
                dto.getSlug(),
                dto.getParentId(),
                dto.getParentName()
        );
    }

    public List<CategoryResponse> toCategoryResponseList(List<CategoryDTO> dtos) {
        return dtos.stream().map(this::toCategoryResponse).toList();
    }

    public ProductResponse toProductResponse(ProductDTO dto) {
        return new ProductResponse(
                dto.getProductId(),
                dto.getSku(),
                dto.getName(),
                dto.getDescription(),
                dto.getPrice(),
                dto.getStockQty(),
                dto.getIsActive(),
                dto.getCategoryId(),
                dto.getCategoryName(),
                dto.getImage()
        );
    }

    public List<ProductResponse> toProductResponseList(List<ProductDTO> dtos) {
        return dtos.stream().map(this::toProductResponse).toList();
    }

    public CartItemResponse toCartItemResponse(CartItemDTO dto) {
        return new CartItemResponse(
                dto.getCartItemId(),
                dto.getProductId(),
                dto.getProductName(),
                dto.getProductSku(),
                dto.getUnitPrice(),
                dto.getQuantity(),
                dto.getSubtotal()
        );
    }

    public CartResponse toCartResponse(CartDTO dto) {
        List<CartItemResponse> items = dto.getItems() != null
                ? dto.getItems().stream().map(this::toCartItemResponse).toList()
                : List.of();
        return new CartResponse(
                dto.getCartId(),
                null,
                dto.getUserId(),
                dto.getStatus(),
                items,
                dto.getTotal()
        );
    }

    public OrderItemResponse toOrderItemResponse(OrderItemDTO dto) {
        return new OrderItemResponse(
                dto.getOrderItemId(),
                dto.getProductId(),
                dto.getProductName(),
                dto.getProductSku(),
                dto.getUnitPrice(),
                dto.getQuantity(),
                dto.getLineTotal()
        );
    }

    public OrderResponse toOrderResponse(OrderDTO dto) {
        List<OrderItemResponse> items = dto.getItems() != null
                ? dto.getItems().stream().map(this::toOrderItemResponse).toList()
                : List.of();
        AddressResponse shipping = dto.getShippingAddress() != null
                ? toAddressResponse(dto.getShippingAddress()) : null;
        AddressResponse billing = dto.getBillingAddress() != null
                ? toAddressResponse(dto.getBillingAddress()) : null;
        OrderTotalsResponse totals = new OrderTotalsResponse(
                dto.getSubtotal(), dto.getTax(), dto.getShippingCost(), dto.getTotal());
        return new OrderResponse(
                dto.getOrderId(),
                dto.getOrderNumber(),
                dto.getOrderStatusName(),
                shipping,
                billing,
                items,
                totals,
                dto.getCreatedAt()
        );
    }

    public List<OrderResponse> toOrderResponseList(List<OrderDTO> dtos) {
        return dtos.stream().map(this::toOrderResponse).toList();
    }

    public List<UserResponse> toUserResponseList(List<UserDTO> dtos) {
        return dtos.stream().map(this::toUserResponse).toList();
    }
}
