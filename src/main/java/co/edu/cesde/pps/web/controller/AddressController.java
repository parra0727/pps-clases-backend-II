package co.edu.cesde.pps.web.controller;

import co.edu.cesde.pps.application.AddressApplicationService;
import co.edu.cesde.pps.dto.AddressDTO;
import co.edu.cesde.pps.web.dto.request.AddressUpsertRequest;
import co.edu.cesde.pps.web.dto.response.AddressResponse;
import co.edu.cesde.pps.web.mapper.WebRequestMapper;
import co.edu.cesde.pps.web.mapper.WebResponseMapper;
import co.edu.cesde.pps.web.security.BearerTokenExtractor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiRoutes.ADDRESSES)
public class AddressController {

    private final AddressApplicationService addressService;
    private final WebRequestMapper requestMapper;
    private final WebResponseMapper responseMapper;
    private final BearerTokenExtractor tokenExtractor;

    public AddressController(AddressApplicationService addressService,
                              WebRequestMapper requestMapper,
                              WebResponseMapper responseMapper,
                              BearerTokenExtractor tokenExtractor) {
        this.addressService = addressService;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.tokenExtractor = tokenExtractor;
    }

    @GetMapping
    public ResponseEntity<List<AddressResponse>> getMyAddresses(HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        List<AddressDTO> addresses = addressService.getMyAddresses(token);
        return ResponseEntity.ok(responseMapper.toAddressResponseList(addresses));
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getMyAddressById(
            @PathVariable Long addressId, HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        AddressDTO address = addressService.getMyAddressById(token, addressId);
        return ResponseEntity.ok(responseMapper.toAddressResponse(address));
    }

    @PostMapping
    public ResponseEntity<AddressResponse> addAddress(
            @Valid @RequestBody AddressUpsertRequest body,
            HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        AddressDTO dto = requestMapper.toAddressDTO(body);
        AddressDTO address = addressService.addAddress(token, dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(responseMapper.toAddressResponse(address));
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            @PathVariable Long addressId,
            @Valid @RequestBody AddressUpsertRequest body,
            HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        AddressDTO dto = requestMapper.toAddressDTO(body);
        AddressDTO address = addressService.updateAddress(token, addressId, dto);
        return ResponseEntity.ok(responseMapper.toAddressResponse(address));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long addressId, HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        addressService.deleteAddress(token, addressId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{addressId}/default")
    public ResponseEntity<AddressResponse> setDefaultAddress(
            @PathVariable Long addressId, HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        AddressDTO address = addressService.setDefaultAddress(token, addressId);
        return ResponseEntity.ok(responseMapper.toAddressResponse(address));
    }
}
