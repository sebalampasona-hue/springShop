package com.example.springshopes.repository;

import com.example.springshopes.model.ElementoCarrello;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ElementoCarrelloRepository extends JpaRepository<ElementoCarrello, Integer> {

    List<ElementoCarrello> findByUtenteIdOrderById(Integer utenteId);

    Optional<ElementoCarrello> findByUtenteIdAndProdottoId(Integer utenteId, Integer prodottoId);

    /**
     * Query PostgreSQL scritta a mano: inserisce il prodotto oppure, se e' gia' nel carrello,
     * aumenta la quantita'. E' un'unica istruzione, quindi due clic veloci non creano doppioni.
     */
    @Modifying
    @NativeQuery("""
            INSERT INTO elemento_carrello (utente_id, prodotto_id, nome, prezzo_unitario, quantita, immagine)
            VALUES (:utenteId, :prodottoId, :nome, :prezzo, 1, :immagine)
            ON CONFLICT (utente_id, prodotto_id) DO UPDATE
            SET quantita = LEAST(elemento_carrello.quantita + 1, 99),
                nome = EXCLUDED.nome,
                prezzo_unitario = EXCLUDED.prezzo_unitario,
                immagine = EXCLUDED.immagine
            """)
    void aggiungi(Integer utenteId, Integer prodottoId, String nome, BigDecimal prezzo, String immagine);
}
