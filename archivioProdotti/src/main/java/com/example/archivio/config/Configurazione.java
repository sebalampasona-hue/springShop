package com.example.archivio.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Legge config.properties una sola volta, al primo utilizzo. */
public final class Configurazione {

    private static final Properties PROPRIETA = carica();

    private Configurazione() {
    }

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

    public static String leggi(String chiave) {
        String valore = PROPRIETA.getProperty(chiave);
        if (valore == null || valore.isBlank()) {
            throw new IllegalStateException("Manca la proprieta' " + chiave + " in config.properties");
        }
        return valore.trim();
    }
}
