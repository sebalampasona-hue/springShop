package com.example.archivio.web;

import com.example.archivio.dao.DatabaseException;
import com.example.archivio.model.Prodotto;
import com.example.archivio.service.ProdottoService;
import com.example.archivio.xml.ProdottoXml;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * API pubblica in XML:
 *   GET /api/prodotti?categoria=libri&limite=4   prodotti a caso ("all" = tutte le categorie)
 *   GET /api/prodotti/101                        un singolo prodotto
 */
@WebServlet({"/api/prodotti", "/api/prodotti/*"})
public class ProdottiApiServlet extends HttpServlet {

    private static final int LIMITE_PREDEFINITO = 4;

    private final ProdottoService service = new ProdottoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String percorso = req.getPathInfo();          // null oppure "/101"
            if (percorso == null || percorso.equals("/")) {
                elenco(req, resp);
            } else {
                dettaglio(percorso.substring(1), resp);
            }
        } catch (DatabaseException e) {
            log("Database non raggiungibile o query fallita", e);
            errore(resp, HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Archivio prodotti momentaneamente non disponibile.");
        }
    }

    private void elenco(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String categoria = req.getParameter("categoria");
        if (categoria == null || categoria.isBlank()) {
            categoria = ProdottoService.TUTTE;
        }

        int limite = LIMITE_PREDEFINITO;
        if (req.getParameter("limite") != null) {
            Integer richiesto = Parametri.intero(req.getParameter("limite"));
            if (richiesto == null || richiesto < 1) {
                errore(resp, HttpServletResponse.SC_BAD_REQUEST, "Il limite deve essere un numero positivo.");
                return;
            }
            limite = richiesto;
        }

        if (!service.esisteCategoria(categoria)) {
            errore(resp, HttpServletResponse.SC_NOT_FOUND, "Categoria non trovata.");
            return;
        }
        prodotti(resp, categoria, service.casuali(categoria, limite));
    }

    private void dettaglio(String testoId, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = Parametri.intero(testoId);
        if (id == null) {
            errore(resp, HttpServletResponse.SC_BAD_REQUEST, "L'id del prodotto deve essere un numero.");
            return;
        }
        Optional<Prodotto> prodotto = service.perId(id);
        if (prodotto.isEmpty()) {
            errore(resp, HttpServletResponse.SC_NOT_FOUND, "Prodotto non trovato.");
            return;
        }
        Prodotto p = prodotto.get();
        prodotti(resp, p.getCategoria().getCodice(), List.of(p));
    }

    private void prodotti(HttpServletResponse resp, String categoria, List<Prodotto> lista)
            throws ServletException, IOException {
        try {
            scrivi(resp, HttpServletResponse.SC_OK, ProdottoXml.prodotti(categoria, lista));
        } catch (XMLStreamException e) {
            throw new ServletException(e);
        }
    }

    private void errore(HttpServletResponse resp, int stato, String messaggio) throws ServletException, IOException {
        try {
            scrivi(resp, stato, ProdottoXml.errore(messaggio));
        } catch (XMLStreamException e) {
            throw new ServletException(e);
        }
    }

    private void scrivi(HttpServletResponse resp, int stato, String xml) throws IOException {
        resp.setStatus(stato);
        resp.setContentType("application/xml;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");      // i prodotti cambiano a ogni richiesta
        resp.getWriter().write(xml);
    }
}
