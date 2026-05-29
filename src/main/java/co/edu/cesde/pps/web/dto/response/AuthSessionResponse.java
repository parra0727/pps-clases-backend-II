package co.edu.cesde.pps.web.dto.response;

import java.time.LocalDateTime;

public record AuthSessionResponse(
        String sessionToken,
        Long id,
        String email,
        String firstName,
        String lastName,
        String role,
        LocalDateTime expiresAt
) {}
