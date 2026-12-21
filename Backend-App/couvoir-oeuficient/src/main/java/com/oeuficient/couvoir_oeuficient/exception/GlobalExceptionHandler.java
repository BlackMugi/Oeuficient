package com.oeuficient.couvoir_oeuficient.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.oeuficient.couvoir_oeuficient.dto.response.ApiError;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, null);
    }

    // 409 : doublon, état incompatible
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(
            ConflictException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, null);
    }

    // 409 : filet de sécurité si une contrainte de la base est violée
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Violation de contrainte sur {} {}",
                request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.CONFLICT,
                "Opération impossible : conflit avec des données existantes",
                request, null);
    }

    // 409 : conflit de verrou / accès concurrent
    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ApiError> handleConcurrency(
            ConcurrencyFailureException ex, HttpServletRequest request) {
        log.warn("Conflit de concurrence sur {} {}",
                request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.CONFLICT,
                "Opération concurrente en cours, veuillez réessayer", request, null);
    }

    // 400 : règle métier non respectée
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(
            BusinessException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request, null);
    }

    // 400 : erreurs @Valid, champ par champ
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fe ->
                errors.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST, "Données invalides", request, errors);
    }

    // 400 : JSON mal formé, date illisible, etc.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST,
                "Corps de la requête invalide ou mal formé", request, null);
    }

    // 400 : paramètre de type incorrect (ex. page=abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST,
                "Paramètre invalide : " + ex.getName(), request, null);
    }

    // 401 : identifiants invalides (login)
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(
            AuthenticationException ex, HttpServletRequest request) {
        String message = (ex instanceof BadCredentialsException)
                ? "Email ou mot de passe incorrect"
                : "Authentification requise";
        return build(HttpStatus.UNAUTHORIZED, message, request, null);
    }

    // 403
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN,
                "Accès refusé : droits insuffisants", request, null);
    }

    // Autres erreurs : exceptions MVC standard (404 route, 405, 415...) puis 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(
            Exception ex, HttpServletRequest request) {

        if (ex instanceof ErrorResponse errorResponse) {
            HttpStatus status = HttpStatus.valueOf(errorResponse.getStatusCode().value());
            String message = switch (status) {
                case NOT_FOUND -> "Ressource inexistante";
                case METHOD_NOT_ALLOWED -> "Méthode HTTP non autorisée";
                case UNSUPPORTED_MEDIA_TYPE -> "Type de contenu non supporté";
                default -> status.is4xxClientError()
                        ? "Requête invalide"
                        : "Erreur interne du serveur";
            };
            return build(status, message, request, null);
        }

        // Le détail reste dans les logs, jamais dans la réponse
        log.error("Erreur inattendue sur {} {}",
                request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur interne est survenue", request, null);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message,
                                           HttpServletRequest request,
                                           Map<String, String> errors) {
        return ResponseEntity.status(status)
                .body(ApiError.of(status, message, request.getRequestURI(), errors));
    }
}