package co.edu.cesde.pps.web.security;

import co.edu.cesde.pps.model.User;
import co.edu.cesde.pps.model.UserSession;
import co.edu.cesde.pps.service.UserSessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class CurrentSessionResolver {

    private final BearerTokenExtractor tokenExtractor;
    private final UserSessionService userSessionService;

    public CurrentSessionResolver(BearerTokenExtractor tokenExtractor,
                                   UserSessionService userSessionService) {
        this.tokenExtractor = tokenExtractor;
        this.userSessionService = userSessionService;
    }

    public UserSession resolveSession(HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        return userSessionService.requireActiveSession(token);
    }

    public User resolveAuthenticatedUser(HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        return userSessionService.requireAuthenticatedUser(token);
    }

    public String extractToken(HttpServletRequest request) {
        return tokenExtractor.extractOrThrow(request);
    }
}
