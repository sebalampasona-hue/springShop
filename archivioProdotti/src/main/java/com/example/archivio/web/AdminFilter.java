package com.example.archivio.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/** Controlla il flag loggedIn prima di OGNI pagina di amministrazione. */
@WebFilter("/admin/*")
public class AdminFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpSession sessione = req.getSession(false);     // false = non crearla se non esiste
        boolean loggedIn = sessione != null && Boolean.TRUE.equals(sessione.getAttribute("loggedIn"));

        if (loggedIn) {
            resp.setHeader("Cache-Control", "no-store");  // dopo il logout "Indietro" non mostra la pagina
            chain.doFilter(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/login");
        }
    }
}
