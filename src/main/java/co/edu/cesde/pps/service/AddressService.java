package co.edu.cesde.pps.service;

import co.edu.cesde.pps.config.AppConfig;
import co.edu.cesde.pps.dto.AddressDTO;
import co.edu.cesde.pps.exception.EntityNotFoundException;
import co.edu.cesde.pps.exception.ValidationException;
import co.edu.cesde.pps.mapper.AddressMapper;
import co.edu.cesde.pps.model.Address;
import co.edu.cesde.pps.model.User;
import co.edu.cesde.pps.repository.AddressRepository;
import co.edu.cesde.pps.util.ValidationUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AddressService {

    private final AddressMapper addressMapper;
    private final AddressRepository addressRepository;
    private final UserService userService;

    public AddressService(AddressRepository addressRepository, UserService userService) {
        this.addressMapper = new AddressMapper();
        this.addressRepository = addressRepository;
        this.userService = userService;
    }

    @Transactional
    public AddressDTO addAddress(Long userId, AddressDTO addressDTO) {
        User user = userService.findUserEntityOrThrow(userId);

        long currentCount = addressRepository.countByUser_UserId(userId);
        if (currentCount >= AppConfig.getMaxAddressesPerUser()) {
            throw new ValidationException("User has reached maximum number of addresses (" +
                    AppConfig.getMaxAddressesPerUser() + ")");
        }

        validateAddressData(addressDTO);

        Address address = addressMapper.toEntity(addressDTO);
        address.setUser(user);

        if (currentCount == 0) {
            address.setIsDefault(true);
        } else if (Boolean.TRUE.equals(address.getIsDefault())) {
            unsetOtherDefaultAddresses(userId);
        }

        user.getAddresses().add(address);
        address = addressRepository.save(address);

        return addressMapper.toDTO(address);
    }

    @Transactional
    public AddressDTO updateAddress(Long addressId, AddressDTO addressDTO) {
        Address address = findAddressEntityOrThrow(addressId);

        validateAddressData(addressDTO);

        address.setType(addressDTO.getType());
        address.setLine1(addressDTO.getLine1());
        address.setLine2(addressDTO.getLine2());
        address.setCity(addressDTO.getCity());
        address.setState(addressDTO.getState());
        address.setCountry(addressDTO.getCountry());
        address.setPostalCode(addressDTO.getPostalCode());

        if (Boolean.TRUE.equals(addressDTO.getIsDefault()) && !Boolean.TRUE.equals(address.getIsDefault())) {
            unsetOtherDefaultAddresses(address.getUser().getUserId());
            address.setIsDefault(true);
        }

        address = addressRepository.save(address);
        return addressMapper.toDTO(address);
    }

    @Transactional
    public AddressDTO updateUserAddress(Long userId, Long addressId, AddressDTO addressDTO) {
        userService.findUserEntityOrThrow(userId);
        Address address = findAddressEntityOrThrow(addressId);

        if (!address.getUser().getUserId().equals(userId)) {
            throw new ValidationException("Address does not belong to user");
        }

        return updateAddress(addressId, addressDTO);
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        User user = userService.findUserEntityOrThrow(userId);
        Address address = findAddressEntityOrThrow(addressId);

        if (!address.getUser().getUserId().equals(userId)) {
            throw new ValidationException("Address does not belong to user");
        }

        user.getAddresses().remove(address);
        addressRepository.delete(address);

        List<Address> remaining = addressRepository.findByUser_UserId(userId);
        if (!remaining.isEmpty() && remaining.stream().noneMatch(a -> Boolean.TRUE.equals(a.getIsDefault()))) {
            Address first = remaining.get(0);
            first.setIsDefault(true);
            addressRepository.save(first);
        }
    }

    @Transactional
    public AddressDTO setDefaultAddress(Long userId, Long addressId) {
        userService.findUserEntityOrThrow(userId);
        Address address = findAddressEntityOrThrow(addressId);

        if (!address.getUser().getUserId().equals(userId)) {
            throw new ValidationException("Address does not belong to user");
        }

        unsetOtherDefaultAddresses(userId);
        address.setIsDefault(true);
        address = addressRepository.save(address);

        return addressMapper.toDTO(address);
    }

    public List<AddressDTO> findUserAddresses(Long userId) {
        userService.findUserEntityOrThrow(userId);
        List<Address> addresses = addressRepository.findByUser_UserId(userId);
        return addressMapper.toDTOList(addresses);
    }

    public AddressDTO findById(Long addressId) {
        return addressMapper.toDTO(findAddressEntityOrThrow(addressId));
    }

    public AddressDTO findUserAddressById(Long userId, Long addressId) {
        userService.findUserEntityOrThrow(userId);
        Address address = findAddressEntityOrThrow(addressId);
        if (!address.getUser().getUserId().equals(userId)) {
            throw new ValidationException("Address does not belong to user");
        }
        return addressMapper.toDTO(address);
    }

    public Address findAddressEntityOrThrow(Long addressId) {
        return addressRepository.findById(addressId)
                .orElseThrow(() -> new EntityNotFoundException("Address", addressId));
    }

    private void validateAddressData(AddressDTO dto) {
        ValidationUtils.validateNotNull(dto.getType(), "type");
        ValidationUtils.validateNotBlank(dto.getLine1(), "line1");
        ValidationUtils.validateNotBlank(dto.getCity(), "city");
        ValidationUtils.validateNotBlank(dto.getState(), "state");
        ValidationUtils.validateNotBlank(dto.getCountry(), "country");
        ValidationUtils.validateNotBlank(dto.getPostalCode(), "postalCode");
    }

    private void unsetOtherDefaultAddresses(Long userId) {
        addressRepository.unsetDefaultByUserId(userId);
    }
}
