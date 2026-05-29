package co.edu.cesde.pps.application;

import co.edu.cesde.pps.dto.UserDTO;
import co.edu.cesde.pps.exception.AuthenticationException;
import co.edu.cesde.pps.model.User;
import co.edu.cesde.pps.model.UserSession;
import co.edu.cesde.pps.security.PasswordHasher;
import co.edu.cesde.pps.service.UserService;
import co.edu.cesde.pps.service.UserSessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthApplicationService {

    private final UserService userService;
    private final UserSessionService userSessionService;
    private final PasswordHasher passwordHasher;

    public AuthApplicationService(UserService userService,
                                   UserSessionService userSessionService,
                                   PasswordHasher passwordHasher) {
        this.userService = userService;
        this.userSessionService = userSessionService;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public UserSession register(String email, String rawPassword, String firstName,
                                 String lastName, String phone) {
        String hash = passwordHasher.hash(rawPassword);
        userService.registerUser(email, hash, firstName, lastName, phone);
        User user = userService.findUserEntityByEmailOrThrow(email);
        return userSessionService.createAuthenticatedSession(user);
    }

    @Transactional
    public UserSession login(String email, String rawPassword) {
        User user = userService.findUserEntityByEmailOrThrow(email);
        if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid email or password");
        }
        return userSessionService.createAuthenticatedSession(user);
    }

    @Transactional
    public UserSession createGuestSession() {
        return userSessionService.createGuestSession();
    }

    @Transactional
    public void logout(String token) {
        UserSession session = userSessionService.findByTokenOrThrow(token);
        userSessionService.expireSession(session.getSessionId());
    }

    @Transactional(readOnly = true)
    public UserDTO getCurrentUser(String token) {
        User user = userSessionService.requireAuthenticatedUser(token);
        return userService.findById(user.getUserId());
    }
}
