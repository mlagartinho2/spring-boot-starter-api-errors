package com.llizzard.apierrors.autoconfig;

import com.llizzard.apiproblems.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.*;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.nio.file.AccessDeniedException;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ProblemDetail> handleApi(ApiException ex, HttpServletRequest req) {
        String incidentId = putIncidentAndCode(ex.errorCode().code());
        logByStatus(ex, ex.errorCode());
        var pd = ProblemFactory.from(ex.errorCode(), ex.detail(), URI.create(req.getRequestURI()), incidentId);
        ex.meta().forEach(pd::setProperty);
        return ResponseEntity.status(ex.errorCode().status()).body(pd);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status, org.springframework.web.context.request.WebRequest request) {
        String incidentId = putIncidentAndCode(CommonErrorCode.VALIDATION.code());
        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.of("field", fe.getField(), "message", fe.getDefaultMessage()))
                .toList();
        log.warn("{}: Validation failed with {} errors", CommonErrorCode.VALIDATION.code(), errors.size());
        var pd = ProblemFactory.from(CommonErrorCode.VALIDATION, "Validation failed",
                URI.create(((ServletWebRequest)request).getRequest().getRequestURI()), incidentId);
        pd.setProperty("errors", errors);
        return ResponseEntity.status(CommonErrorCode.VALIDATION.status()).body(pd);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleForbidden(Exception ex, HttpServletRequest req) {
        String incidentId = putIncidentAndCode(CommonErrorCode.FORBIDDEN.code());
        log.warn("{}: {}", CommonErrorCode.FORBIDDEN.code(), ex.getMessage());
        var pd = ProblemFactory.from(CommonErrorCode.FORBIDDEN, "Forbidden",
                URI.create(req.getRequestURI()), incidentId);
        return ResponseEntity.status(CommonErrorCode.FORBIDDEN.status()).body(pd);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ProblemDetail> handleAny(Throwable ex, HttpServletRequest req) {
        String incidentId = putIncidentAndCode(CommonErrorCode.INTERNAL.code());
        log.error("Unhandled exception", ex);
        var pd = ProblemFactory.from(CommonErrorCode.INTERNAL, "An unexpected error occurred",
                URI.create(req.getRequestURI()), incidentId);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(pd);
    }

    private String putIncidentAndCode(String code) {
        MDC.put("incidentId", UUID.randomUUID().toString());
        MDC.put("errorCode", code);
        return MDC.get("incidentId");
    }
    private void logByStatus(Throwable ex, ErrorCode code) {
        if (code.status().is5xxServerError()) log.error("{}: {}", code.code(), ex.getMessage(), ex);
        else log.warn("{}: {}", code.code(), ex.getMessage());
    }
}
