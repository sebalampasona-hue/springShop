package com.example.archivio.dao;

/** Errore di accesso al database. */
// RuntimeException: chi chiama il DAO non e' obbligato a dichiararla, come sarebbe con SQLException.
// La servlet la intercetta e risponde con un messaggio per l'utente.
public class DatabaseException extends RuntimeException {

    // causa: l'errore SQL originale, conservato per il log
    public DatabaseException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
