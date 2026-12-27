package com.example.springshopes.service;

import com.example.springshopes.model.ElementoCarrello;
import com.example.springshopes.model.ProdottoArchivio;
import com.example.springshopes.repository.ElementoCarrelloRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CarrelloService {

    private static final int QUANTITA_MASSIMA = 99;

    private final ElementoCarrelloRepository elementi;
    private final UtenteService utenteService;
    private final ArchivioClient archivio;

    public CarrelloService(ElementoCarrelloRepository elementi, UtenteService utenteService, ArchivioClient archivio) {
        this.elementi = elementi;
        this.utenteService = utenteService;
        this.archivio = archivio;
    }

    public List<ElementoCarrello> contenuto() {
        return elementi.findByUtenteIdOrderById(utenteService.corrente().getId());
    }

    /** Dal browser arriva solo l'id: nome e prezzo li chiediamo all'archivio, cosi' non si possono falsificare. */
    @Transactional
    public void aggiungi(int prodottoId) {
        ProdottoArchivio p = archivio.trovaProdotto(prodottoId);
        if (!p.disponibile()) {
            throw new OperazioneNonValidaException("\"" + p.nome() + "\" non è disponibile.");
        }
        elementi.aggiungi(utenteService.corrente().getId(), p.id(), p.nome(), p.prezzo(), p.immagine());
    }

    @Transactional
    public void cambiaQuantita(int prodottoId, int quantita) {
        if (quantita < 1 || quantita > QUANTITA_MASSIMA) {
            throw new OperazioneNonValidaException("La quantità deve essere tra 1 e " + QUANTITA_MASSIMA + ".");
        }
        // Nessun save(): dentro la transazione JPA si accorge della modifica e fa l'UPDATE
        trova(prodottoId).setQuantita(quantita);
    }

    @Transactional
    public void rimuovi(int prodottoId) {
        elementi.delete(trova(prodottoId));
    }

    private ElementoCarrello trova(int prodottoId) {
        return elementi.findByUtenteIdAndProdottoId(utenteService.corrente().getId(), prodottoId)
                .orElseThrow(() -> new NonTrovatoException("Il prodotto non è nel carrello."));
    }
}
