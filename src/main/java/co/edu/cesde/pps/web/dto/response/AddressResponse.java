package co.edu.cesde.pps.web.dto.response;

import co.edu.cesde.pps.enums.AddressType;

public record AddressResponse(
        @com.fasterxml.jackson.annotation.JsonProperty("id") Long addressId,
        AddressType type,
        String line1,
        String line2,
        String city,
        String state,
        String country,
        String postalCode,
        Boolean isDefault
) {}
