package co.edu.cesde.pps.application;

import co.edu.cesde.pps.dto.AddressDTO;
import co.edu.cesde.pps.model.User;
import co.edu.cesde.pps.service.AddressService;
import co.edu.cesde.pps.service.UserSessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AddressApplicationService {

    private final AddressService addressService;
    private final UserSessionService userSessionService;

    public AddressApplicationService(AddressService addressService,
                                      UserSessionService userSessionService) {
        this.addressService = addressService;
        this.userSessionService = userSessionService;
    }

    public List<AddressDTO> getMyAddresses(String token) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return addressService.findUserAddresses(user.getUserId());
    }

    public AddressDTO getMyAddressById(String token, Long addressId) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return addressService.findUserAddressById(user.getUserId(), addressId);
    }

    @Transactional
    public AddressDTO addAddress(String token, AddressDTO addressDTO) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return addressService.addAddress(user.getUserId(), addressDTO);
    }

    @Transactional
    public AddressDTO updateAddress(String token, Long addressId, AddressDTO addressDTO) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return addressService.updateUserAddress(user.getUserId(), addressId, addressDTO);
    }

    @Transactional
    public void deleteAddress(String token, Long addressId) {
        User user = userSessionService.requireAuthenticatedUser(token);
        addressService.deleteAddress(user.getUserId(), addressId);
    }

    @Transactional
    public AddressDTO setDefaultAddress(String token, Long addressId) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return addressService.setDefaultAddress(user.getUserId(), addressId);
    }
}
