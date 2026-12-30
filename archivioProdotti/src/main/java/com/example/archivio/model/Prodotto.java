package com.example.archivio.model;

import java.math.BigDecimal;

/** Una riga della tabella prodotto, con la sua categoria. */
public class Prodotto {

    private Integer id;              // null finche' il prodotto non e' stato salvato
    private String nome;
    private String descrizione;
    private BigDecimal prezzo;       // BigDecimal: double sbaglia gli arrotondamenti sui soldi
    private String marca;
    // percorso nel front-end, per esempio images/tablet.jpg
    private String immagine;
    private boolean disponibile;
    private Categoria categoria;

    // Getter e setter. Le JSP usano i getter: ${prodotto.nome} chiama getNome()
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }

    public BigDecimal getPrezzo() { return prezzo; }
    public void setPrezzo(BigDecimal prezzo) { this.prezzo = prezzo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getImmagine() { return immagine; }
    public void setImmagine(String immagine) { this.immagine = immagine; }

    public boolean isDisponibile() { return disponibile; }
    public void setDisponibile(boolean disponibile) { this.disponibile = disponibile; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}
