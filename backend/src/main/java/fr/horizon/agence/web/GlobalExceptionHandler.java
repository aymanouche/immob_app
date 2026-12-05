package fr.horizon.agence.web;

import fr.horizon.agence.web.dto.ErreurReponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErreurReponse> validation(MethodArgumentNotValidException ex) {
        Map<String, String> champs = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> champs.putIfAbsent(err.getField(), err.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new ErreurReponse("Certains champs sont invalides.", champs));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErreurReponse> illisible() {
        return ResponseEntity.badRequest().body(new ErreurReponse(
                "Le corps de la requête est illisible ou contient une valeur non reconnue.", Map.of()));
    }

    @ExceptionHandler(MetierException.class)
    ResponseEntity<ErreurReponse> metier(MetierException ex) {
        return ResponseEntity.status(ex.getStatus()).body(new ErreurReponse(ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(IntrouvableException.class)
    ResponseEntity<ErreurReponse> introuvable(IntrouvableException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErreurReponse(ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ErreurReponse> identifiants() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErreurReponse("Email ou mot de passe incorrect.", Map.of()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ErreurReponse> interdit() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErreurReponse("Accès refusé.", Map.of()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ErreurReponse> parametre() {
        return ResponseEntity.badRequest()
                .body(new ErreurReponse("Un paramètre a une valeur non reconnue.", Map.of()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErreurReponse> integrite() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErreurReponse(
                "Opération impossible : des données liées empêchent cette modification.", Map.of()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ErreurReponse> routeInconnue() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErreurReponse("Cette ressource n'existe pas.", Map.of()));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ErreurReponse> methodeInterdite() {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new ErreurReponse("Cette méthode HTTP n'est pas disponible ici.", Map.of()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErreurReponse> autre(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErreurReponse("Une erreur interne est survenue.", Map.of()));
    }
}
