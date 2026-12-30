package com.example.archivio.web;

import com.example.archivio.dao.DatabaseException;
import com.example.archivio.model.Immagine;
import com.example.archivio.service.ProdottoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/** API pubblica: GET /api/immagini/7 restituisce il file di un'immagine caricata dall'amministratore. */
@WebServlet("/api/immagini/*")
public class ImmaginiApiServlet extends HttpServlet {

    private final ProdottoService service = new ProdottoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String percorso = req.getPathInfo();          // null oppure "/7"
            Integer id = percorso == null ? null : Parametri.intero(percorso.substring(1));
            Optional<Immagine> immagine = id == null ? Optional.empty() : service.immagine(id);
            if (immagine.isEmpty()) {
                RispostaXml.errore(resp, HttpServletResponse.SC_NOT_FOUND, "Immagine non trovata.");
                return;
            }
            resp.setContentType(immagine.get().tipo());
            // Il browser deve fidarsi del tipo dichiarato, senza provare a indovinarlo
            resp.setHeader("X-Content-Type-Options", "nosniff");
            // Un id corrisponde sempre allo stesso file: il browser puo' conservarlo per un giorno
            resp.setHeader("Cache-Control", "public, max-age=86400");
            resp.setContentLength(immagine.get().dati().length);
            resp.getOutputStream().write(immagine.get().dati());   // byte, non testo: niente getWriter()
        } catch (DatabaseException e) {
            log("Database non raggiungibile o query fallita", e);
            RispostaXml.errore(resp, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Archivio prodotti momentaneamente non disponibile.");
        }
    }
}
