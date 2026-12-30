package com.example.springshopes.web;

import com.example.springshopes.service.CarrelloService;
import com.example.springshopes.xml.NegozioXml;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.*;

/** Ogni operazione restituisce il carrello aggiornato in XML. */
@RestController
@RequestMapping(path = "/api/carrello", produces = APPLICATION_XML_VALUE + ";charset=UTF-8")
public class CarrelloController {

    private final CarrelloService service;
    public CarrelloController(CarrelloService service) {
        this.service = service;
    }

    @GetMapping
    public String carrello() {
        return NegozioXml.carrello(service.contenuto());
    }

    @PostMapping("/elementi")
    public String aggiungi(@RequestParam int idProdotto) {
        service.aggiungi(idProdotto);
        return carrello();
    }

    @PutMapping("/elementi/{idProdotto}")
    public String cambiaQuantita(@PathVariable int idProdotto, @RequestParam int quantita) {
        service.cambiaQuantita(idProdotto, quantita);
        return carrello();
    }

    @DeleteMapping("/elementi/{idProdotto}")
    public String rimuovi(@PathVariable int idProdotto) {
        service.rimuovi(idProdotto);
        return carrello();
    }
}
