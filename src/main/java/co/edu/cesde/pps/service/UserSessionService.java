package co.edu.cesde.pps.service;

import co.edu.cesde.pps.config.AppConfig;
import co.edu.cesde.pps.exception.AuthenticationException;
import co.edu.cesde.pps.exception.EntityNotFoundException;
import co.edu.cesde.pps.model.User;
import co.edu.cesde.pps.model.UserSession;
import co.edu.cesde.pps.repository.UserSessionRepository;
import co.edu.cesde.pps.security.SessionTokenGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserSessionService {

    private final UserSessionRepository userSessionRepository;
    private final SessionTokenGenerator sessionTokenGenerator;

    public UserSessionService(UserSessionRepository userSessionRepository,
                              SessionTokenGenerator sessionTokenGenerator) {
        this.userSessionRepository = userSessionRepository;
        this.sessionTokenGenerator = sessionTokenGenerator;
    }

    @Transactional
    public UserSession createGuestSession() {
        String token = generateUniqueToken();
        UserSession session = UserSession.builder()
                .user(null)
                .sessionToken(token)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(AppConfig.getGuestSessionTimeoutHours()))
                .build();
        return userSessionRepository.save(session);
    }

    @Transactional
    public UserSession createAuthenticatedSession(User user) {
        String token = generateUniqueToken();
        UserSession session = UserSession.builder()
                .user(user)
                .sessionToken(token)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(AppConfig.getUserSessionTimeoutHours()))
                .build();
        return userSessionRepository.save(session);
    }

    public UserSession findByIdOrThrow(Long sessionId) {
        return userSessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("UserSession", sessionId));
    }

    public UserSession findByTokenOrThrow(String token) {
        return userSessionRepository.findBySessionToken(token)
                .orElseThrow(() -> new AuthenticationException("Invalid or expired session token"));
    }

    public UserSession requireActiveSession(String token) {
        UserSession session = findByTokenOrThrow(token);
        if (session.isExpired()) {
            throw new AuthenticationException("Session has expired");
        }
        return session;
    }

    public User requireAuthenticatedUser(String token) {
        UserSession session = requireActiveSession(token);
        if (session.isGuestSession()) {
            throw new AuthenticationException("Authentication required");
        }
        return session.getUser();
    }

    public List<UserSession> findActiveSessionsByUser(Long userId) {
        return userSessionRepository.findByUser_UserIdAndExpiresAtAfterOrderByCreatedAtDesc(
                userId, LocalDateTime.now());
    }

    @Transactional
    public void expireSession(Long sessionId) {
        UserSession session = findByIdOrThrow(sessionId);
        session.setExpiresAt(LocalDateTime.now().minusSeconds(1));
        userSessionRepository.save(session);
    }

    private String generateUniqueToken() {
        String token;
        do {
            token = sessionTokenGenerator.generateToken();
        } while (userSessionRepository.existsBySessionToken(token));
        return token;
    }
}
