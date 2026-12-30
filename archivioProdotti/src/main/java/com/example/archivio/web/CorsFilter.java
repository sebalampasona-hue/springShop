package com.example.archivio.web;

import com.example.archivio.config.Configurazione;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Il front-end sta su localhost:8080 e questa API su localhost:8081: per il browser sono
 * origini diverse e bloccherebbe la risposta. Questa intestazione autorizza il front-end.
 */
@WebFilter("/api/*")
public class CorsFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        // L'origine autorizzata si legge da config.properties
        resp.setHeader("Access-Control-Allow-Origin", Configurazione.leggi("cors.origine"));
        // Fa proseguire la richiesta verso la servlet: senza questa riga si fermerebbe qui
        chain.doFilter(req, resp);
    }
}
