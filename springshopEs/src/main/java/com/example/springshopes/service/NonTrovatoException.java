package com.example.springshopes.service;

/** Il dato richiesto non esiste (HTTP 404). */
public class NonTrovatoException extends RuntimeException {

    public NonTrovatoException(String messaggio) {
        super(messaggio);
    }
}
