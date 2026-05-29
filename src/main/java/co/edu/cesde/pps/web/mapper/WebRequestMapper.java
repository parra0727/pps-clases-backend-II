package co.edu.cesde.pps.web.mapper;

import co.edu.cesde.pps.dto.AddressDTO;
import co.edu.cesde.pps.dto.CategoryDTO;
import co.edu.cesde.pps.dto.ProductDTO;
import co.edu.cesde.pps.web.dto.request.*;
import org.springframework.stereotype.Component;

@Component
public class WebRequestMapper {

    public AddressDTO toAddressDTO(AddressUpsertRequest request) {
        AddressDTO dto = new AddressDTO();
        dto.setType(request.type());
        dto.setLine1(request.line1());
        dto.setLine2(request.line2());
        dto.setCity(request.city());
        dto.setState(request.state());
        dto.setCountry(request.country());
        dto.setPostalCode(request.postalCode());
        dto.setIsDefault(request.isDefault() != null ? request.isDefault() : false);
        return dto;
    }

    public CategoryDTO toCategoryDTO(CategoryUpsertRequest request) {
        CategoryDTO dto = new CategoryDTO();
        dto.setName(request.name());
        dto.setSlug(request.slug());
        dto.setParentId(request.parentId());
        return dto;
    }

    public ProductDTO toProductDTO(ProductUpsertRequest request) {
        ProductDTO dto = new ProductDTO();
        dto.setSku(request.sku());
        dto.setName(request.name());
        dto.setDescription(request.description());
        dto.setPrice(request.price());
        dto.setStockQty(request.stockQty());
        dto.setIsActive(request.isActive() != null ? request.isActive() : true);
        dto.setCategoryId(request.categoryId());
        dto.setImage(request.image());
        return dto;
    }
}
