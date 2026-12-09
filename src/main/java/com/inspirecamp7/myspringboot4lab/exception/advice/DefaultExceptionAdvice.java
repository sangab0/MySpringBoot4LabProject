package com.inspirecamp7.myspringboot4lab.exception.advice;

import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class DefaultExceptionAdvice {

    // 비즈니스 예외 처리
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorObject> handleResourceNotFoundException(
            BusinessException ex) {

        return error(ex.getHttpStatus(), ex.getMessage());
    }

    // 잘못된 JSON 요청 처리
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorObject> handleException(
            HttpMessageNotReadableException ex) {

        return error(HttpStatus.BAD_REQUEST, "Invalid request body");
    }

    // 입력값 검증 오류 처리
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(e -> errors.put(
                        e.getField(),
                        e.getDefaultMessage()));

        ValidationErrorResponse response =
                new ValidationErrorResponse(
                        400,
                        "입력항목 검증 오류",
                        LocalDateTime.now(),
                        errors
                );

        return ResponseEntity.badRequest().body(response);
    }

    // 데이터베이스 제약조건 위반 처리
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorObject> handleConflict(
            DataIntegrityViolationException ex) {

        return error(
                HttpStatus.CONFLICT,
                "Database constraint violation");
    }

    // 서버 내부 오류 처리
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorObject> handleException(
            RuntimeException ex) {

        log.error(ex.getMessage(), ex);

        if (ex instanceof org.springframework.web.ErrorResponse response) {
            return error(
                    HttpStatus.valueOf(response.getStatusCode().value()),
                    response.getBody().getDetail());
        }

        return error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error");
    }

    // 공통 오류 응답 생성
    private ResponseEntity<ErrorObject> error(
            HttpStatus status, String message) {

        ErrorObject body = new ErrorObject();

        body.setStatusCode(status.value());
        body.setMessage(message);

        return ResponseEntity.status(status).body(body);
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class ValidationErrorResponse {

        private int status;
        private String message;
        private LocalDateTime timestamp;
        private Map<String, String> errors;
    }
}