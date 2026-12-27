package com.example.archivio.dao;

import com.example.archivio.config.Configurazione;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Apre le connessioni verso PostgreSQL. Chi le apre deve chiuderle (try-with-resources). */
final class Database {

    static {
        try {
            // In Tomcat il driver contenuto nel .war va caricato esplicitamente
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Database() {
    }

    static Connection apri() throws SQLException {
        return DriverManager.getConnection(
                Configurazione.leggi("db.url"),
                Configurazione.leggi("db.user"),
                Configurazione.leggi("db.password"));
    }
}
