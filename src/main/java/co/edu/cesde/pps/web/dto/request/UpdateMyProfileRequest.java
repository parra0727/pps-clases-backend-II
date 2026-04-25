package co.edu.cesde.pps.web.dto.request;

public record UpdateMyProfileRequest(
        String firstName,
        String lastName,
        String phone
) {}
