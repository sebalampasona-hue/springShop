package com.example.springshopes.service;

/** L'archivio prodotti e' spento o ha risposto con un errore (HTTP 503). */
public class ArchivioNonDisponibileException extends RuntimeException {

    public ArchivioNonDisponibileException(Throwable causa) {
        super("Archivio prodotti non raggiungibile. Riprova più tardi.", causa);
    }
}
