package co.edu.cesde.pps.web.dto.error;

import java.time.LocalDateTime;

public record ApiErrorResponse(
        ApiErrorCode code,
        String message,
        int httpStatus,
        LocalDateTime timestamp,
        String path
) {
    public static ApiErrorResponse of(ApiErrorCode code, String message, int httpStatus, String path) {
        return new ApiErrorResponse(code, message, httpStatus, LocalDateTime.now(), path);
    }
}
