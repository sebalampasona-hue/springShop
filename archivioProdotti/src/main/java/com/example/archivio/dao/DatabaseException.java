package com.example.archivio.dao;

/** Errore di accesso al database. */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
