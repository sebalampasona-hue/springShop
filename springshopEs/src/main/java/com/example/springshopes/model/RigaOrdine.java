package com.example.springshopes.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;

/** Un prodotto acquistato, con i dati che aveva al momento dell'ordine. */
@Entity
public class RigaOrdine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordine_id")
    private Ordine ordine;

    private Integer prodottoId;
    private String nome;
    private String marca;
    private String descrizione;
    private BigDecimal prezzoUnitario;
    private int quantita;
    private String immagine;

    protected RigaOrdine() {           // richiesto da JPA
    }

    public RigaOrdine(ProdottoArchivio p, int quantita) {
        this.prodottoId = p.id();
        this.nome = p.nome();
        this.marca = p.marca();
        this.descrizione = p.descrizione();
        this.prezzoUnitario = p.prezzo();
        this.immagine = p.immagine();
        this.quantita = quantita;
    }

    void setOrdine(Ordine ordine) { this.ordine = ordine; }

    public Integer getProdottoId() { return prodottoId; }
    public String getNome() { return nome; }
    public String getMarca() { return marca; }
    public String getDescrizione() { return descrizione; }
    public BigDecimal getPrezzoUnitario() { return prezzoUnitario; }
    public int getQuantita() { return quantita; }
    public String getImmagine() { return immagine; }
}
