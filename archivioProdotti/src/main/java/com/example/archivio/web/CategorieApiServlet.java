package com.example.archivio.web;

import com.example.archivio.dao.DatabaseException;
import com.example.archivio.service.ProdottoService;
import com.example.archivio.xml.ProdottoXml;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.xml.stream.XMLStreamException;
import java.io.IOException;

/** API pubblica in XML: GET /api/categorie restituisce le categorie presenti nel database. */
@WebServlet("/api/categorie")
public class CategorieApiServlet extends HttpServlet {

    // Unico campo: non conserva dati degli utenti, perche' la servlet e' condivisa da tutte le richieste
    private final ProdottoService service = new ProdottoService();

    /** Se il database non risponde: 503 con un messaggio in XML. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            RispostaXml.scrivi(resp, HttpServletResponse.SC_OK, ProdottoXml.categorie(service.categorie()));
        } catch (DatabaseException e) {
            log("Database non raggiungibile o query fallita", e);
            RispostaXml.errore(resp, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Archivio prodotti momentaneamente non disponibile.");
        } catch (XMLStreamException e) {
            throw new ServletException(e);
        }
    }
}
