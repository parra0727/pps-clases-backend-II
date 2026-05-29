package co.edu.cesde.pps.web.dto.request;

import jakarta.validation.constraints.NotNull;

public record ToggleActiveRequest(
        @NotNull Boolean isActive
) {}
