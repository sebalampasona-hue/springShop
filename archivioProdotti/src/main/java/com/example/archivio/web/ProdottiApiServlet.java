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

import static com.example.archivio.web.RispostaXml.errore;
import static com.example.archivio.web.RispostaXml.scrivi;

/**
 * API pubblica in XML:
 *   GET /api/prodotti?categoria=libri&limite=4   prodotti a caso ("all" = tutte le categorie)
 *   GET /api/prodotti/101                        un singolo prodotto
 */
@WebServlet({"/api/prodotti", "/api/prodotti/*"})
public class ProdottiApiServlet extends HttpServlet {

    private static final int LIMITE_PREDEFINITO = 4;

    private final ProdottoService service = new ProdottoService();

    /** Sceglie fra elenco e dettaglio. Se il database non risponde: 503 con un messaggio in XML. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String percorso = req.getPathInfo();          // null oppure "/101"
            if (percorso == null || percorso.equals("/")) {
                elenco(req, resp);
            } else {
                dettaglio(percorso.substring(1), req, resp);
            }
        } catch (DatabaseException e) {
            log("Database non raggiungibile o query fallita", e);
            errore(resp, HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Archivio prodotti momentaneamente non disponibile.");
        }
    }

    /** Controlla i parametri (limite: 400, categoria: 404) e restituisce prodotti a caso. */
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
        prodotti(req, resp, categoria, service.casuali(categoria, limite));
    }

    /** Un solo prodotto. Lo usa springshopEs per avere nome e prezzo sicuri. */
    private void dettaglio(String testoId, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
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
        prodotti(req, resp, p.getCategoria().getCodice(), List.of(p));
    }

    /** Scrive la risposta positiva: codice 200 e lista dei prodotti in XML. */
    private void prodotti(HttpServletRequest req, HttpServletResponse resp, String categoria, List<Prodotto> lista)
            throws ServletException, IOException {
        try {
            scrivi(resp, HttpServletResponse.SC_OK, ProdottoXml.prodotti(categoria, lista, indirizzoBase(req)));
        } catch (XMLStreamException e) {
            throw new ServletException(e);
        }
    }

    /** Indirizzo di questa applicazione, per esempio http://localhost:8081/archivioProdotti */
    private String indirizzoBase(HttpServletRequest req) {
        String url = req.getRequestURL().toString();
        return url.substring(0, url.length() - req.getRequestURI().length()) + req.getContextPath();
    }
}
