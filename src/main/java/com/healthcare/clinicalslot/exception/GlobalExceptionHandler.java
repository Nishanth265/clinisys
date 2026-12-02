package com.healthcare.clinicalslot.exception;

import com.healthcare.clinicalslot.common.ApiErrorResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DoctorNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(DoctorNotFoundException ex){
        return build(HttpStatus.NOT_FOUND,ex.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public  ResponseEntity<ApiErrorResponse> validationException(MethodArgumentNotValidException ex){
        Map<String,String> errors = ex.getBindingResult().getFieldErrors().stream().
                collect(Collectors.toMap(FieldError::getField,FieldError::getDefaultMessage,(first,second)->first+", "+second));
        return  build(HttpStatus.BAD_REQUEST,"VALIDATION FAILED",errors);
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ApiErrorResponse> duplicateEmail(DuplicateEmailException ex){
        return build(HttpStatus.CONFLICT, ex.getMessage(),Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> argumentTypeException(MethodArgumentTypeMismatchException ex){
        return build(HttpStatus.BAD_REQUEST,"ArgumentTypeMismatch"+ex.getName(),Map.of());
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiErrorResponse> parameterValidation(HandlerMethodValidationException ex) {
        return build(HttpStatus.BAD_REQUEST, "Invalid request parameter", Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> dataIntegrity(DataIntegrityViolationException ex) {
        String cause = ex.getMostSpecificCause().getMessage();
        if (cause != null && cause.contains("uk_users_email")) {
            return build(HttpStatus.CONFLICT, "Email already exists", Map.of());
        }
        throw ex;   // some other violation: don't mislabel it
    }

    @ExceptionHandler(SlotOverLapException.class)
    public ResponseEntity<ApiErrorResponse> slotException(SlotOverLapException ex){
        return build(HttpStatus.CONFLICT,"Slot overlaps an existing slot for this doctor",Map.of());
    }

    @ExceptionHandler(SlotNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> slotNotAvailable(SlotNotFoundException ex){
        return build(HttpStatus.NOT_FOUND,ex.getMessage(),Map.of());
    }

    @ExceptionHandler(SlotNotAvailableException.class)
    public ResponseEntity<ApiErrorResponse> slotNotAvailable(SlotNotAvailableException ex){
        return build(HttpStatus.CONFLICT,ex.getMessage(),Map.of());
    }

    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> slotNotAvailable(PatientNotFoundException ex){
        return build(HttpStatus.NOT_FOUND,ex.getMessage(),Map.of());
    }

    @ExceptionHandler(NotPatientException.class)
    public ResponseEntity<ApiErrorResponse> slotNotAvailable(NotPatientException ex){
        return build(HttpStatus.FORBIDDEN,ex.getMessage(),Map.of());
    }

    private ResponseEntity<ApiErrorResponse> build(HttpStatus status, String message, Map<String,String> fieldErrors){

        ApiErrorResponse body = new ApiErrorResponse(message,status.value(), LocalDateTime.now(),fieldErrors);
        return ResponseEntity.status(status).body(body);
    }
}
