package com.as.anushasharma.exception;

import com.as.anushasharma.payload.UserManagementResponse;
import com.as.anushasharma.util.MessageUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserManagementException.class)
    public ResponseEntity<UserManagementResponse<Object>> handleUserManagementException(UserManagementException ex) {
        UserManagementResponse<Object> response = UserManagementResponse.errorResponse(ex.getCode(), ex.getArgs());
        return ResponseEntity.status(ex.getStatus()).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<UserManagementResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        UserManagementResponse<Object> response = UserManagementResponse.builder()
                .success(false)
                .message(MessageUtil.getErrorMessage("GEN001"))
                .data(fieldErrors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<UserManagementResponse<Object>> handleAccessDenied(AccessDeniedException ex) {
        UserManagementResponse<Object> response = UserManagementResponse.errorResponse("GEN003");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<UserManagementResponse<Object>> handleGenericException(Exception ex) {
        UserManagementResponse<Object> response = UserManagementResponse.errorResponse("GEN002");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}