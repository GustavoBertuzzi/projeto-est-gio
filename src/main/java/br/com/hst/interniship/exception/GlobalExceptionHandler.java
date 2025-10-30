package br.com.hst.interniship.exception;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.BaseResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.*;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<BaseResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {

        String idRequest = null;

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new BaseResponse(
                        idRequest,
                        OperationCode.PERSON_NotFound.getCode(),
                        ex.getMessage(),
                        null,
                        HttpStatus.NOT_FOUND
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        String idRequest = null;
        if (ex.getBindingResult().getTarget() != null) {
            try {
                // Attempts to get the requestId from the error object
                Object target = ex.getBindingResult().getTarget();
                if (target.getClass().getDeclaredField("requestID") != null) {
                    idRequest = (String) target.getClass().getDeclaredField("requestID").get(target);
                }
            } catch (Exception e) {
                idRequest = null;
            }
        }

        List<String> allErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());
        String errorMessage = allErrors.isEmpty() ? "Validation error" : String.join("; ", allErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new BaseResponse(
                        idRequest,
                        OperationCode.ARGUMENT_NullOrEmpty.getCode(),
                        errorMessage,
                        null,
                        HttpStatus.BAD_REQUEST
                ));
    }
}
