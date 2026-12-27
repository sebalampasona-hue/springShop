package com.example.springshopes.model;

import java.math.BigDecimal;

/** Prodotto ricevuto dall'archivio via API. Non e' una entity: non sta nel nostro database. */
public record ProdottoArchivio(int id, String nome, String descrizione, BigDecimal prezzo,
                               String marca, String immagine, boolean disponibile) {
}
