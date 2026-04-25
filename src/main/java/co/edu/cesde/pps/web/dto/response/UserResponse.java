package co.edu.cesde.pps.web.dto.response;

public record UserResponse(
        Long userId,
        String email,
        String firstName,
        String lastName,
        String phone,
        String status,
        String role
) {}
