package com.example.springshopes.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Ordine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utente_id")
    private Utente utente;

    private LocalDateTime creatoIl;
    private BigDecimal totale = BigDecimal.ZERO;

    // STRING: nel database si salva il nome (ANNULLATO) e non la posizione nell'enum
    @Enumerated(EnumType.STRING)
    private StatoOrdine stato = StatoOrdine.CONFERMATO;

    // cascade: salvando l'ordine si salvano anche le sue righe
    @OneToMany(mappedBy = "ordine", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<RigaOrdine> righe = new ArrayList<>();

    protected Ordine() {               // richiesto da JPA
    }

    public Ordine(Utente utente, LocalDateTime creatoIl) {
        this.utente = utente;
        this.creatoIl = creatoIl;
    }

    /** Aggiunge la riga e aggiorna il totale. */
    public void aggiungi(RigaOrdine riga) {
        riga.setOrdine(this);
        righe.add(riga);
        totale = totale.add(riga.getPrezzoUnitario().multiply(BigDecimal.valueOf(riga.getQuantita())));
    }

    /** L'ordine non viene cancellato: cambia stato e resta nello storico. */
    public void annulla() {
        stato = StatoOrdine.ANNULLATO;
    }

    public Integer getId() { return id; }
    public LocalDateTime getCreatoIl() { return creatoIl; }
    public BigDecimal getTotale() { return totale; }
    public StatoOrdine getStato() { return stato; }
    public List<RigaOrdine> getRighe() { return righe; }
}
