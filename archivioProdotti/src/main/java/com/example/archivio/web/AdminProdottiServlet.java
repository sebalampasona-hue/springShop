package com.example.archivio.web;

import com.example.archivio.model.Prodotto;
import com.example.archivio.service.ProdottoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Pagine di amministrazione (protette da AdminFilter):
 *   GET  /admin/prodotti              elenco
 *   GET  /admin/prodotti/nuovo        form vuoto
 *   GET  /admin/prodotti/modifica?id= form compilato
 *   POST /admin/prodotti/salva        inserisce o aggiorna
 *   POST /admin/prodotti/elimina      cancella
 */
@WebServlet({"/admin/prodotti", "/admin/prodotti/*"})
public class AdminProdottiServlet extends HttpServlet {

    private final ProdottoService service = new ProdottoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String azione = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (azione) {
            case "/" -> elenco(req, resp);
            case "/nuovo" -> {
                Prodotto nuovo = new Prodotto();
                nuovo.setDisponibile(true);
                form(req, resp, nuovo);
            }
            case "/modifica" -> {
                Optional<Prodotto> prodotto = cerca(req.getParameter("id"));
                if (prodotto.isPresent()) {
                    form(req, resp, prodotto.get());
                } else {
                    tornaElenco(req, resp, "Prodotto non trovato.");
                }
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String azione = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (azione) {
            case "/salva" -> salva(req, resp);
            case "/elimina" -> {
                Integer id = Parametri.intero(req.getParameter("id"));
                boolean eliminato = id != null && service.elimina(id);
                tornaElenco(req, resp, eliminato ? "Prodotto eliminato." : "Prodotto non trovato.");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void elenco(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("prodotti", service.tutti());
        // Il messaggio va mostrato una volta sola: lo sposto dalla sessione alla richiesta
        req.setAttribute("messaggio", req.getSession().getAttribute("messaggio"));
        req.getSession().removeAttribute("messaggio");
        req.getRequestDispatcher("/WEB-INF/views/prodotti.jsp").forward(req, resp);
    }

    private void form(HttpServletRequest req, HttpServletResponse resp, Prodotto p) throws ServletException, IOException {
        req.setAttribute("prodotto", p);
        req.setAttribute("categorie", service.categorie());
        req.getRequestDispatcher("/WEB-INF/views/form.jsp").forward(req, resp);
    }

    private void salva(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String testoId = req.getParameter("id");
        Prodotto p = leggiForm(req);

        // id presente ma non numerico: non deve diventare un inserimento
        if (testoId != null && !testoId.isBlank() && p.getId() == null) {
            tornaElenco(req, resp, "Prodotto non trovato.");
            return;
        }

        List<String> errori = service.valida(p);
        if (!errori.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("errori", errori);
            form(req, resp, p);         // ripropone il form con i valori gia' scritti
            return;
        }
        tornaElenco(req, resp, service.salva(p) ? "Prodotto salvato." : "Prodotto non trovato.");
    }

    private Prodotto leggiForm(HttpServletRequest req) {
        Prodotto p = new Prodotto();
        p.setId(Parametri.intero(req.getParameter("id")));
        p.setNome(testo(req, "nome"));
        p.setMarca(testo(req, "marca"));
        p.setDescrizione(testo(req, "descrizione"));
        p.setImmagine(testo(req, "immagine"));
        p.setDisponibile(req.getParameter("disponibile") != null);
        try {
            p.setPrezzo(new BigDecimal(testo(req, "prezzo").replace(',', '.')));
        } catch (NumberFormatException e) {
            p.setPrezzo(null);          // sara' segnalato da valida()
        }
        Integer categoriaId = Parametri.intero(req.getParameter("categoria"));
        service.categorie().stream()
                .filter(c -> categoriaId != null && c.getId() == categoriaId)
                .findFirst()
                .ifPresent(p::setCategoria);
        return p;
    }

    private String testo(HttpServletRequest req, String nome) {
        String valore = req.getParameter(nome);
        return valore == null ? "" : valore.trim();
    }

    private Optional<Prodotto> cerca(String testoId) {
        Integer id = Parametri.intero(testoId);
        return id == null ? Optional.empty() : service.perId(id);
    }

    /** Dopo una POST si fa sempre un redirect: ricaricando la pagina non si ripete l'operazione. */
    private void tornaElenco(HttpServletRequest req, HttpServletResponse resp, String messaggio) throws IOException {
        req.getSession().setAttribute("messaggio", messaggio);
        resp.sendRedirect(req.getContextPath() + "/admin/prodotti");
    }
}
