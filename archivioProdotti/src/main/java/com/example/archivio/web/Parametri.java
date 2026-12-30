package com.example.archivio.web;

/** Conversione dei parametri ricevuti dal browser. */
final class Parametri {

    private Parametri() {
    }

    /** Restituisce null se il testo non e' un numero intero. */
    static Integer intero(String testo) {
        try {
            return Integer.valueOf(testo);
        } catch (NumberFormatException e) {
            // Lo gestisce chi chiama: di solito risponde "non trovato" o "richiesta non valida"
            return null;
        }
    }
}
