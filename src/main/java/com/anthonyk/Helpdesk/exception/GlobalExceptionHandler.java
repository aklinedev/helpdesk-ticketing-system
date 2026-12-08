package com.anthonyk.Helpdesk.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.anthonyk.Helpdesk.exception.dto.ErrorResponseDTO;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Helper

    private ResponseEntity<ErrorResponseDTO> buildErrorResponse(
            HttpStatus status, String message) {

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(status.value(), message);

        return new ResponseEntity<>(errorResponse, status);
    }

    // Ticket

    @ExceptionHandler(InvalidTicketUpdateException.class)
    public ResponseEntity<ErrorResponseDTO> handleTicketUpdateException(
            InvalidTicketUpdateException exception) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(TicketNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleTicketNotFoundException(
            TicketNotFoundException exception) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(InvalidTicketStatusTransitionException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidTicketStatusTransitionException(
            InvalidTicketStatusTransitionException exception) {

        return buildErrorResponse(
                HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(TicketImmutableException.class)
    public ResponseEntity<ErrorResponseDTO> handleTicketImmutableException(
            TicketImmutableException exception) {

        return buildErrorResponse(
                HttpStatus.FORBIDDEN, exception.getMessage());
    }

    // General

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationExceptions(
            MethodArgumentNotValidException exception) {

        FieldError fieldError = exception.getFieldError();

        String message = fieldError == null
                ? "Validation failed"
                : fieldError.getDefaultMessage();

        return buildErrorResponse(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidInput() {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Request contains invalid or malformed data");
    }

    // User

    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<ErrorResponseDTO> handleDuplicateUserException(
            DuplicateUserException exception) {

        return buildErrorResponse(
                HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidPasswordException(
            InvalidPasswordException exception) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(InvalidRoleChangeException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidRoleChangeException(
            InvalidRoleChangeException exception) {

        return buildErrorResponse(
                HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(InvalidUserUpdateException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidUserUpdateException(
            InvalidUserUpdateException exception) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleUserNotFoundException(
            UserNotFoundException exception) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND, exception.getMessage());
    }

    // Global unexpected error

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGeneralException() {

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred");
    }
}