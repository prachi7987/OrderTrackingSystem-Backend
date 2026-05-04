package com.order.app.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        String errorMessage = ex.getMessage();
        return new ResponseEntity<>(errorMessage, HttpStatus.BAD_REQUEST);
    }
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new HashMap<>();

		ex.getBindingResult().getFieldErrors().forEach(error -> {
			errors.put(error.getField(), error.getDefaultMessage());
		}); 

		return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
	}
	
	 @ExceptionHandler(IllegalStateException.class)
	    public ResponseEntity<Map<String, String>> handleIllegalState(IllegalStateException ex) {
	        Map<String, String> error = new HashMap<>();
	        error.put("error", ex.getMessage());
	        return ResponseEntity.badRequest().body(error);
	    }
	 
	 @ExceptionHandler(ResourceNotFoundException.class)
	    public ResponseEntity<Map<String, Object>> handleResourceNotFoundException(ResourceNotFoundException ex) {
	        Map<String, Object> errorBody = new HashMap<>();
	        errorBody.put("timestamp", LocalDateTime.now());
	        errorBody.put("status", HttpStatus.NOT_FOUND.value());
	        errorBody.put("error", "Resource Not Found");
	        errorBody.put("message", ex.getMessage()); // e.g., "Product not found with id : '123'"
	        
	        return new ResponseEntity<>(errorBody, HttpStatus.NOT_FOUND);
	    }
}
