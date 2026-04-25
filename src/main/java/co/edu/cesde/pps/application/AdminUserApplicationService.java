package co.edu.cesde.pps.application;

import co.edu.cesde.pps.dto.UserDTO;
import co.edu.cesde.pps.security.PasswordHasher;
import co.edu.cesde.pps.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminUserApplicationService {

    private final UserService userService;
    private final PasswordHasher passwordHasher;

    public AdminUserApplicationService(UserService userService, PasswordHasher passwordHasher) {
        this.userService = userService;
        this.passwordHasher = passwordHasher;
    }

    public List<UserDTO> getAllUsers() {
        return userService.findAllUsers();
    }

    public UserDTO getUserById(Long userId) {
        return userService.findById(userId);
    }

    @Transactional
    public UserDTO createAdminUser(String email, String rawPassword, String firstName,
                                    String lastName, String phone) {
        String hash = passwordHasher.hash(rawPassword);
        return userService.createAdminUser(email, hash, firstName, lastName, phone);
    }

    @Transactional
    public UserDTO updateAdminUser(Long userId, String firstName, String lastName, String phone) {
        return userService.updateAdminUser(userId, firstName, lastName, phone);
    }

    @Transactional
    public void deleteUser(Long userId) {
        userService.deleteUser(userId);
    }
}
