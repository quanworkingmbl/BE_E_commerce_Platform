package com.ecommerce.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    VALIDATION_ERROR("VALIDATION_ERROR", HttpStatus.BAD_REQUEST, "Validation failed"),
    UNAUTHORIZED("UNAUTHORIZED", HttpStatus.UNAUTHORIZED, "Unauthorized"),
    FORBIDDEN("FORBIDDEN", HttpStatus.FORBIDDEN, "Access denied"),
    NOT_FOUND("NOT_FOUND", HttpStatus.NOT_FOUND, "Resource not found"),
    CONFLICT("CONFLICT", HttpStatus.CONFLICT, "Resource conflict"),
    INVALID_CREDENTIALS("INVALID_CREDENTIALS", HttpStatus.UNAUTHORIZED, "Invalid email or password"),
    TOKEN_EXPIRED("TOKEN_EXPIRED", HttpStatus.UNAUTHORIZED, "Token expired"),
    TOKEN_INVALID("TOKEN_INVALID", HttpStatus.UNAUTHORIZED, "Invalid token"),
    RATE_LIMIT_EXCEEDED("RATE_LIMIT_EXCEEDED", HttpStatus.TOO_MANY_REQUESTS, "Too many login attempts"),
    INSUFFICIENT_STOCK("INSUFFICIENT_STOCK", HttpStatus.BAD_REQUEST, "Insufficient stock"),
    INVALID_COUPON("INVALID_COUPON", HttpStatus.BAD_REQUEST, "Invalid coupon"),
    INVALID_ORDER_STATUS("INVALID_ORDER_STATUS", HttpStatus.BAD_REQUEST, "Invalid order status transition"),
    ORDER_NOT_CANCELLABLE("ORDER_NOT_CANCELLABLE", HttpStatus.BAD_REQUEST, "Order cannot be cancelled"),
    REVIEW_NOT_ALLOWED("REVIEW_NOT_ALLOWED", HttpStatus.BAD_REQUEST, "Review not allowed"),
    REVIEW_ALREADY_EXISTS("REVIEW_ALREADY_EXISTS", HttpStatus.CONFLICT, "Review already exists"),
    RETURN_NOT_ELIGIBLE("RETURN_NOT_ELIGIBLE", HttpStatus.BAD_REQUEST, "Return not eligible"),
    INVALID_RETURN_STATUS("INVALID_RETURN_STATUS", HttpStatus.BAD_REQUEST, "Invalid return status transition"),
    NOTIFICATION_NOT_FOUND("NOTIFICATION_NOT_FOUND", HttpStatus.NOT_FOUND, "Notification not found"),
    INTERNAL_ERROR("INTERNAL_ERROR", HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");

    private final String code;
    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(String code, HttpStatus status, String defaultMessage) {
        this.code = code;
        this.status = status;
        this.defaultMessage = defaultMessage;
    }
}
