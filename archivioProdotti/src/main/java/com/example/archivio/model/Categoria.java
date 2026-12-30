package com.example.archivio.model;

/** Una riga della tabella categoria. */
public class Categoria {

    // final: i valori si assegnano nel costruttore e non cambiano piu'
    private final int id;
    // codice: usato nelle URL e nell'XML (libri). nome: mostrato all'utente (Libri)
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
