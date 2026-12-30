package com.example.springshopes.service;

import com.example.springshopes.model.ElementoCarrello;
import com.example.springshopes.model.Ordine;
import com.example.springshopes.model.ProdottoArchivio;
import com.example.springshopes.model.RigaOrdine;
import com.example.springshopes.model.StatoOrdine;
import com.example.springshopes.model.Utente;
import com.example.springshopes.repository.ElementoCarrelloRepository;
import com.example.springshopes.repository.OrdineRepository;
import com.example.springshopes.repository.UtenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrdineService {

    private final OrdineRepository ordini;
    private final ElementoCarrelloRepository elementi;
    private final UtenteRepository utenti;
    private final UtenteService utenteService;
    private final ArchivioClient archivio;

    public OrdineService(OrdineRepository ordini, ElementoCarrelloRepository elementi, UtenteRepository utenti,
                         UtenteService utenteService, ArchivioClient archivio) {
        this.ordini = ordini;
        this.elementi = elementi;
        this.utenti = utenti;
        this.utenteService = utenteService;
        this.archivio = archivio;
    }

    /**
     * Trasforma il carrello in ordine: o riesce tutto (ordine creato e carrello svuotato) o niente.
     * noRollbackFor: se un prezzo e' cambiato l'ordine non parte, ma il prezzo nuovo resta nel carrello.
     */
    @Transactional(noRollbackFor = OperazioneNonValidaException.class)
    public Ordine checkout() {
        Utente utente = utenteService.corrente();
        utenti.blocca(utente.getId());       // un doppio clic non crea due ordini

        List<ElementoCarrello> carrello = elementi.findByUtenteIdOrderById(utente.getId());
        if (carrello.isEmpty()) {
            throw new OperazioneNonValidaException("Il carrello è vuoto.");
        }

        Ordine ordine = new Ordine(utente, LocalDateTime.now());
        boolean prezziCambiati = false;
        for (ElementoCarrello e : carrello) {
            ProdottoArchivio p = archivio.trovaProdotto(e.getProdottoId());
            if (!p.disponibile()) {
                throw new OperazioneNonValidaException(
                        "\"" + p.nome() + "\" non è più disponibile: rimuovilo dal carrello per continuare.");
            }
            if (p.prezzo().compareTo(e.getPrezzoUnitario()) != 0) {
                e.setPrezzoUnitario(p.prezzo());
                prezziCambiati = true;
            }
            ordine.aggiungi(new RigaOrdine(p, e.getQuantita()));
        }
        if (prezziCambiati) {
            throw new OperazioneNonValidaException(
                    "Alcuni prezzi sono cambiati: controlla il nuovo totale e conferma di nuovo.");
        }

        ordini.save(ordine);
        elementi.deleteAll(carrello);
        return ordine;
    }

    public List<Ordine> storico() {
        return ordini.findByUtenteIdOrderByIdDesc(utenteService.corrente().getId());
    }

    public Ordine dettaglio(int id) {
        return ordini.trovaConRighe(id, utenteService.corrente().getId())
                .orElseThrow(() -> new NonTrovatoException("Ordine non trovato."));
    }

    /**
     * Annulla un ordine dell'utente corrente. dettaglio() controlla che esista e che sia suo.
     * Nessun save(): dentro la transazione JPA si accorge del nuovo stato e fa l'UPDATE.
     */
    @Transactional
    public Ordine annulla(int id) {
        Ordine ordine = dettaglio(id);
        if (ordine.getStato() == StatoOrdine.ANNULLATO) {
            throw new OperazioneNonValidaException("L'ordine è già stato annullato.");
        }
        ordine.annulla();
        return ordine;
    }
}
