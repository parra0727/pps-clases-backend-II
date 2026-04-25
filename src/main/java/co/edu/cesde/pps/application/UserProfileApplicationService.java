package co.edu.cesde.pps.application;

import co.edu.cesde.pps.dto.UserDTO;
import co.edu.cesde.pps.exception.AuthenticationException;
import co.edu.cesde.pps.model.User;
import co.edu.cesde.pps.security.PasswordHasher;
import co.edu.cesde.pps.service.UserService;
import co.edu.cesde.pps.service.UserSessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserProfileApplicationService {

    private final UserService userService;
    private final UserSessionService userSessionService;
    private final PasswordHasher passwordHasher;

    public UserProfileApplicationService(UserService userService,
                                          UserSessionService userSessionService,
                                          PasswordHasher passwordHasher) {
        this.userService = userService;
        this.userSessionService = userSessionService;
        this.passwordHasher = passwordHasher;
    }

    public UserDTO getMyProfile(String token) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return userService.findById(user.getUserId());
    }

    @Transactional
    public UserDTO updateMyProfile(String token, String firstName, String lastName, String phone) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return userService.updateProfile(user.getUserId(), firstName, lastName, phone);
    }

    @Transactional
    public void changeMyPassword(String token, String currentPassword, String newPassword) {
        User user = userSessionService.requireAuthenticatedUser(token);
        if (!passwordHasher.matches(currentPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Current password is incorrect");
        }
        String newHash = passwordHasher.hash(newPassword);
        userService.updatePasswordHash(user.getUserId(), newHash);
    }
}
