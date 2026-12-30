package com.example.archivio.web;

import com.example.archivio.xml.ProdottoXml;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;

import javax.xml.stream.XMLStreamException;
import java.io.IOException;

/** Invio delle risposte XML, comune a tutte le servlet dell'API. */
final class RispostaXml {

    private RispostaXml() {
    }

    /** Invia l'XML con il codice HTTP indicato. */
    static void scrivi(HttpServletResponse resp, int stato, String xml) throws IOException {
        resp.setStatus(stato);
        resp.setContentType("application/xml;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");      // i dati possono cambiare a ogni richiesta
        resp.getWriter().write(xml);
    }

    /** Invia un errore nel formato che il front-end sa leggere (testoErrore in comune.js). */
    static void errore(HttpServletResponse resp, int stato, String messaggio) throws ServletException, IOException {
        try {
            scrivi(resp, stato, ProdottoXml.errore(messaggio));
        } catch (XMLStreamException e) {
            throw new ServletException(e);
        }
    }
}
