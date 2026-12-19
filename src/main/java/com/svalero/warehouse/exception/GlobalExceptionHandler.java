package com.svalero.warehouse.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404: CategoryNotFoundException y todas las demás XxxNotFoundException
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundException(NotFoundException exception) {
        logger.warn("404 Not Found: {}", exception.getMessage());
        ErrorResponse errorResponse = new ErrorResponse(404, exception.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    // 409: nombre duplicado, categoría con productos...
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflictException(ConflictException exception) {
        logger.warn("409 Conflict: {}", exception.getMessage());
        ErrorResponse errorResponse = new ErrorResponse(409, exception.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    // 400: la petición no cumple una regla de negocio (por ejemplo, no hay stock suficiente)
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException exception) {
        logger.warn("400 Bad request: {}", exception.getMessage());
        ErrorResponse errorResponse = new ErrorResponse(400, exception.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // 400: falla alguna validación del DTO (@NotBlank, @Pattern, @Min...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        ErrorResponse errorResponse = new ErrorResponse(400, "Validation error");
        exception.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            errorResponse.getErrors().put(fieldName, error.getDefaultMessage());
        });
        logger.warn("400 Validation error: {}", errorResponse.getErrors());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // 400: un id o un filtro con tipo incorrecto (/categories/abc, ?priority=abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException exception) {
        logger.warn("400 Invalid parameter: {}", exception.getName());
        ErrorResponse errorResponse = new ErrorResponse(400, "Invalid parameter: " + exception.getName());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // 400: falta un parámetro obligatorio de la URL (/movements/between sin "from" o sin "to")
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(MissingServletRequestParameterException exception) {
        logger.warn("400 Missing parameter: {}", exception.getParameterName());
        ErrorResponse errorResponse = new ErrorResponse(400, "Missing parameter: " + exception.getParameterName());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // 400: el cuerpo no es un JSON válido
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException exception) {
        logger.warn("400 Malformed JSON request");
        ErrorResponse errorResponse = new ErrorResponse(400, "Malformed JSON request");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // 404: la ruta no existe (/loquesea)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFoundException(NoResourceFoundException exception) {
        logger.warn("404 Route not found: {}", exception.getResourcePath());
        ErrorResponse errorResponse = new ErrorResponse(404, "Route not found");
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    // 405: la ruta existe pero no con ese método (DELETE /categories)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException exception) {
        logger.warn("405 Method not allowed: {}", exception.getMethod());
        ErrorResponse errorResponse = new ErrorResponse(405, "Method not allowed");
        return new ResponseEntity<>(errorResponse, HttpStatus.METHOD_NOT_ALLOWED);
    }

    // 500: cualquier otro error inesperado
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception exception) {
        logger.error("500 Internal server error", exception);
        ErrorResponse errorResponse = new ErrorResponse(500, "Internal server error");
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
