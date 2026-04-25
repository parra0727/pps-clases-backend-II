package co.edu.cesde.pps.web.dto.error;

import java.time.LocalDateTime;
import java.util.List;

public record ApiFieldErrorResponse(
        ApiErrorCode code,
        String message,
        int httpStatus,
        LocalDateTime timestamp,
        String path,
        List<FieldError> fieldErrors
) {
    public record FieldError(String field, String message) {}

    public static ApiFieldErrorResponse of(String message, int httpStatus, String path,
                                            List<FieldError> fieldErrors) {
        return new ApiFieldErrorResponse(
                ApiErrorCode.VALIDATION_ERROR, message, httpStatus,
                LocalDateTime.now(), path, fieldErrors);
    }
}
