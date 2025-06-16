package com.dzikriananda.multimatic_backend.util;

import com.dzikriananda.multimatic_backend.enums.Status;
import com.dzikriananda.multimatic_backend.model.ResponseClass;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 400 Bad Request
    public @ResponseBody Map<String, String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> response = new LinkedHashMap<>();
        StringBuilder errMessage = new StringBuilder();

        //Field Error
        //Triggered when a field-level annotation like @NotEmpty, @Email, etc., fails.
        // Example: @NotEmpty(message = "Username is required") → Affects only username.
        ex.getBindingResult().getFieldErrors().forEach(error -> {
                    System.out.println("Field: " + error.getField() + " | Rejected Value: " + error.getRejectedValue());
                    System.out.println("Error Message: " + error.getDefaultMessage()); // Debugging log
                    errMessage.append(error.getDefaultMessage()).append(" | ");
                }
        );

        //Global Error
        //Triggered when a class-level annotation like @ValidUsernameOrEmail fails.
        //Since it validates the entire object, it is considered a global error, not a field error.
        ex.getBindingResult().getGlobalErrors().forEach(error -> {
            System.out.println("Global Error: " + error.getDefaultMessage());
            errMessage.append(error.getDefaultMessage()).append(" | ");
        });

        response.put("status","Error");
        response.put("message", errMessage.toString());
        return response;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT) // 409 Conflict
    public @ResponseBody ResponseClass<?> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        String message;
        if (ex.getMessage().contains("users_email_key") || ex.getMessage().contains("unique_email")) { // Check for email unique constraint
            message = "Email already exists. Please use a different email.";
        } else if (ex.getMessage().contains("users_username_key")) { // Check for username unique constraint
            message = "Username already exists. Please use a different username.";
        } else {
            message = "A database error occurred. Please try again.";
        }
        ResponseClass<?> response = new ResponseClass<>(null, Status.Error.name(),message);
        return response;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDenied(AccessDeniedException ex) {
        return new ResponseEntity<>("Access Denied. You do not have permission to access this resource.", HttpStatus.FORBIDDEN);
    }

}
