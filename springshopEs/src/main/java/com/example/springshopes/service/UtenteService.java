package com.example.springshopes.service;

import com.example.springshopes.model.Utente;
import com.example.springshopes.repository.UtenteRepository;
import org.springframework.stereotype.Service;

/** Quando ci sara' il login bastera' cambiare questo metodo: tutto il resto usa gia' l'utente. */
@Service
public class UtenteService {

    private static final String UTENTE_PREDEFINITO = "cliente";

    private final UtenteRepository utenti;

    public UtenteService(UtenteRepository utenti) {
        this.utenti = utenti;
    }

    public Utente corrente() {
        return utenti.findByUsername(UTENTE_PREDEFINITO)
                .orElseThrow(() -> new IllegalStateException("Utente predefinito mancante"));
    }
}
