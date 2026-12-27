package com.example.springshopes.service;

/** La richiesta viola una regola del negozio (HTTP 409). */
public class OperazioneNonValidaException extends RuntimeException {

    public OperazioneNonValidaException(String messaggio) {
        super(messaggio);
    }
}
