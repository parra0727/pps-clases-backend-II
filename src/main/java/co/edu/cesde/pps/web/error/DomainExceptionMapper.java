package co.edu.cesde.pps.web.error;

import co.edu.cesde.pps.exception.*;
import co.edu.cesde.pps.exception.ProductHasDependenciesException;
import co.edu.cesde.pps.web.dto.error.ApiErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class DomainExceptionMapper {

    public HttpStatus toHttpStatus(BusinessException ex) {
        return switch (ex) {
            case AuthenticationException e -> HttpStatus.UNAUTHORIZED;
            case AuthorizationException e  -> HttpStatus.FORBIDDEN;
            case EntityNotFoundException e -> HttpStatus.NOT_FOUND;
            case DuplicateEntityException e        -> HttpStatus.CONFLICT;
            case ProductHasDependenciesException e -> HttpStatus.CONFLICT;
            case ValidationException e            -> HttpStatus.BAD_REQUEST;
            case InsufficientStockException e -> HttpStatus.UNPROCESSABLE_ENTITY;
            case InvalidCartStateException e  -> HttpStatus.UNPROCESSABLE_ENTITY;
            case CartMergeException e         -> HttpStatus.UNPROCESSABLE_ENTITY;
            default                           -> HttpStatus.BAD_REQUEST;
        };
    }

    public ApiErrorCode toErrorCode(BusinessException ex) {
        return switch (ex) {
            case AuthenticationException e  -> ApiErrorCode.AUTHENTICATION_ERROR;
            case AuthorizationException e   -> ApiErrorCode.AUTHORIZATION_ERROR;
            case EntityNotFoundException e  -> ApiErrorCode.ENTITY_NOT_FOUND;
            case DuplicateEntityException e        -> ApiErrorCode.DUPLICATE_ENTITY;
            case ProductHasDependenciesException e -> ApiErrorCode.BUSINESS_ERROR;
            case InsufficientStockException e -> ApiErrorCode.INSUFFICIENT_STOCK;
            case InvalidCartStateException e  -> ApiErrorCode.INVALID_CART_STATE;
            case CartMergeException e         -> ApiErrorCode.CART_ERROR;
            case ValidationException e        -> ApiErrorCode.VALIDATION_ERROR;
            default                           -> ApiErrorCode.BUSINESS_ERROR;
        };
    }
}
