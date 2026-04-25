package co.edu.cesde.pps.web.dto.request;

public record UpdateAdminUserRequest(
        String firstName,
        String lastName,
        String phone
) {}
