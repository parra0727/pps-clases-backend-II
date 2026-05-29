package co.edu.cesde.pps.web.error;

import co.edu.cesde.pps.exception.BusinessException;
import co.edu.cesde.pps.web.dto.error.ApiErrorCode;
import co.edu.cesde.pps.web.dto.error.ApiErrorResponse;
import co.edu.cesde.pps.web.dto.error.ApiFieldErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

@Component
public class ErrorResponseFactory {

    private final DomainExceptionMapper exceptionMapper;

    public ErrorResponseFactory(DomainExceptionMapper exceptionMapper) {
        this.exceptionMapper = exceptionMapper;
    }

    public ApiErrorResponse fromBusinessException(BusinessException ex, String path) {
        HttpStatus status = exceptionMapper.toHttpStatus(ex);
        ApiErrorCode code = exceptionMapper.toErrorCode(ex);
        return ApiErrorResponse.of(code, ex.getMessage(), status.value(), path);
    }

    public ApiFieldErrorResponse fromValidationException(MethodArgumentNotValidException ex, String path) {
        List<ApiFieldErrorResponse.FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> new ApiFieldErrorResponse.FieldError(fe.getField(), fe.getDefaultMessage()))
                .toList();
        return ApiFieldErrorResponse.of("Validation failed", HttpStatus.BAD_REQUEST.value(),
                path, fieldErrors);
    }

    public ApiErrorResponse fromMessage(ApiErrorCode code, String message, String path) {
        return ApiErrorResponse.of(code, message, HttpStatus.BAD_REQUEST.value(), path);
    }

    public ApiErrorResponse internalError(String path) {
        return ApiErrorResponse.of(ApiErrorCode.INTERNAL_ERROR,
                "An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR.value(), path);
    }
}
