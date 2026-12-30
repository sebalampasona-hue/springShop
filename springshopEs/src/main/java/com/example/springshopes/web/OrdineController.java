package com.example.springshopes.web;

import com.example.springshopes.service.OrdineService;
import com.example.springshopes.xml.NegozioXml;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/ordini", produces = MediaType.APPLICATION_XML_VALUE + ";charset=UTF-8")
public class OrdineController {

    private final OrdineService service;

    public OrdineController(OrdineService service) {
        this.service = service;
    }

    /** Checkout: crea l'ordine dal carrello. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String checkout() {
        return NegozioXml.ordine(service.checkout());
    }

    @GetMapping
    public String storico() {
        return NegozioXml.ordini(service.storico());
    }

    @GetMapping("/{id}")
    public String dettaglio(@PathVariable int id) {
        return NegozioXml.ordine(service.dettaglio(id));
    }

    /** Annulla l'ordine e lo restituisce aggiornato. POST e non DELETE: l'ordine resta nel database. */
    @PostMapping("/{id}/annulla")
    public String annulla(@PathVariable int id) {
        return NegozioXml.ordine(service.annulla(id));
    }
}
