package com.example.archivio.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Legge config.properties una sola volta, al primo utilizzo. */
public final class Configurazione {

    // static: il file viene letto una volta sola, quando la classe viene usata per la prima volta
    private static final Properties PROPRIETA = carica();

    // Costruttore privato: la classe ha solo metodi static, non serve crearne oggetti
    private Configurazione() {
    }

    /** Cerca il file fra le risorse del .war e ne legge le coppie chiave=valore. */
    private static Properties carica() {
        Properties p = new Properties();
        try (InputStream in = Configurazione.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new IllegalStateException("File config.properties non trovato");
            }
            p.load(in);
            return p;
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile leggere config.properties", e);
        }
    }

    /** Restituisce il valore di una chiave. Se manca lancia subito un errore chiaro, invece di dare null. */
    public static String leggi(String chiave) {
        String valore = PROPRIETA.getProperty(chiave);
        if (valore == null || valore.isBlank()) {
            throw new IllegalStateException("Manca la proprieta' " + chiave + " in config.properties");
        }
        return valore.trim();
    }
}
