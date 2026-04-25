package co.edu.cesde.pps.web.security;

import co.edu.cesde.pps.exception.AuthorizationException;
import co.edu.cesde.pps.model.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class AdminAccessGuard {

    private static final String ADMIN_ROLE = "ADMIN";

    private final CurrentSessionResolver sessionResolver;

    public AdminAccessGuard(CurrentSessionResolver sessionResolver) {
        this.sessionResolver = sessionResolver;
    }

    public User requireAdmin(HttpServletRequest request) {
        User user = sessionResolver.resolveAuthenticatedUser(request);
        if (!ADMIN_ROLE.equalsIgnoreCase(user.getRole().getName())) {
            throw new AuthorizationException("Admin access required");
        }
        return user;
    }
}
