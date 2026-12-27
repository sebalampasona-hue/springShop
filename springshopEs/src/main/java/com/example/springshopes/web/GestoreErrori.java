package com.example.springshopes.web;

import com.example.springshopes.service.ArchivioNonDisponibileException;
import com.example.springshopes.service.NonTrovatoException;
import com.example.springshopes.service.OperazioneNonValidaException;
import com.example.springshopes.xml.NegozioXml;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Trasforma le eccezioni dei controller in un messaggio XML che il front-end mostra all'utente. */
@RestControllerAdvice(basePackageClasses = GestoreErrori.class)
public class GestoreErrori {

    private static final Logger log = LoggerFactory.getLogger(GestoreErrori.class);

    @ExceptionHandler(NonTrovatoException.class)
    public ResponseEntity<String> nonTrovato(NonTrovatoException e) {
        return risposta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(OperazioneNonValidaException.class)
    public ResponseEntity<String> nonValida(OperazioneNonValidaException e) {
        return risposta(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<String> parametri(Exception e) {
        return risposta(HttpStatus.BAD_REQUEST, "Richiesta non valida.");
    }

    @ExceptionHandler(ArchivioNonDisponibileException.class)
    public ResponseEntity<String> archivio(ArchivioNonDisponibileException e) {
        log.warn("Archivio prodotti non disponibile", e);
        return risposta(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    @ExceptionHandler({DataAccessException.class, TransactionException.class})
    public ResponseEntity<String> database(Exception e) {
        log.error("Errore del database", e);
        return risposta(HttpStatus.SERVICE_UNAVAILABLE, "Database non disponibile. Riprova più tardi.");
    }

    private ResponseEntity<String> risposta(HttpStatus stato, String messaggio) {
        return ResponseEntity.status(stato)
                .contentType(MediaType.parseMediaType("application/xml;charset=UTF-8"))
                .body(NegozioXml.errore(messaggio));
    }
}
