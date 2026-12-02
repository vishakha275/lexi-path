package com.vishakha.Lexi;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

@RestControllerAdvice 
public class GlobalExceptionHandler {
    private static final Logger log =LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(HandlerMethodValidationException ex){
        List<ValidationError> records=new ArrayList<>();
        ex.getParameterValidationResults().forEach(result->{
            
            result.getResolvableErrors().forEach(error->{
                String name=result.getMethodParameter().getParameterName();
                String fieldName=name==null?null:name;
                records.add(new ValidationError(fieldName,error.getDefaultMessage()));
            });
        });
        return ResponseEntity.badRequest().body(Map.of("status",400,"errors",records));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String,Object>> handleIntegrity(DataIntegrityViolationException ex){
        String errorMessage=ex.getMostSpecificCause().getMessage();
        List<ValidationError> records=new ArrayList<>();
        records.add(new ValidationError("unknown", "This data conflicts with an existing record"));
        log.warn("Data Conflict: {}",errorMessage,ex);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("status",409,"errors",records));
    }

    @ExceptionHandler(DuplicateWordException.class)
    public ResponseEntity<Map<String,Object>> handleDuplicates(DuplicateWordException ex){
        List<ValidationError> records=new ArrayList<>();
        records.add(new ValidationError("word", "That word already exists"));
        log.warn("Word already exists: {}",ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("status",409,"errors",records));
    }
}
