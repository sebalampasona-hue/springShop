package com.example.archivio.model;

/** Una riga della tabella immagine: il tipo (per esempio image/png) e il contenuto del file. */
public record Immagine(String tipo, byte[] dati) {

    /** Inizio dell'indirizzo delle immagini caricate: api/immagini/7 */
    public static final String PERCORSO = "api/immagini/";
}
