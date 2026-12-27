package com.example.archivio.model;

/** Una riga della tabella categoria. */
public class Categoria {

    private final int id;
    private final String codice;
    private final String nome;

    public Categoria(int id, String codice, String nome) {
        this.id = id;
        this.codice = codice;
        this.nome = nome;
    }

    public int getId() { return id; }
    public String getCodice() { return codice; }
    public String getNome() { return nome; }
}
