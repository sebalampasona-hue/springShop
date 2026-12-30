package com.example.archivio.web;

import com.example.archivio.config.Configurazione;
import com.example.archivio.model.Immagine;
import com.example.archivio.model.Prodotto;
import com.example.archivio.service.ProdottoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Pagine di amministrazione (protette da AdminFilter):
 *   GET  /admin/prodotti              elenco, con i filtri testo, categoria, disponibile e ordine
 *   GET  /admin/prodotti/nuovo        form vuoto
 *   GET  /admin/prodotti/modifica?id= form compilato
 *   POST /admin/prodotti/salva        inserisce o aggiorna
 *   POST /admin/prodotti/elimina      cancella
 */
@WebServlet({"/admin/prodotti", "/admin/prodotti/*"})
// Permette di ricevere file dal form e ne limita la dimensione
@MultipartConfig(maxFileSize = ProdottoService.IMMAGINE_MASSIMA)
public class AdminProdottiServlet extends HttpServlet {

    private final ProdottoService service = new ProdottoService();

    /** Pagine da mostrare. getPathInfo() e' la parte dopo /admin/prodotti, per esempio "/nuovo". */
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

    /** Operazioni che modificano i dati: salvataggio ed eliminazione. */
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

    /** Prepara i dati e li passa alla JSP: la servlet e' il Controller, la JSP e' la View. */
    private void elenco(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // I filtri arrivano nell'indirizzo: /admin/prodotti?testo=java&disponibile=si
        String disponibile = req.getParameter("disponibile");
        req.setAttribute("prodotti", service.cerca(
                req.getParameter("testo"),
                Parametri.intero(req.getParameter("categoria")),
                "si".equals(disponibile) ? Boolean.TRUE : "no".equals(disponibile) ? Boolean.FALSE : null,
                req.getParameter("ordine")));
        req.setAttribute("categorie", service.categorie());
        req.setAttribute("frontend", Configurazione.leggi("cors.origine"));   // per le immagini originali
        // Il messaggio va mostrato una volta sola: lo sposto dalla sessione alla richiesta
        req.setAttribute("messaggio", req.getSession().getAttribute("messaggio"));
        req.getSession().removeAttribute("messaggio");
        req.getRequestDispatcher("/WEB-INF/views/prodotti.jsp").forward(req, resp);
    }

    /** Mostra il form, vuoto o compilato. Le categorie servono per il menu a tendina. */
    private void form(HttpServletRequest req, HttpServletResponse resp, Prodotto p) throws ServletException, IOException {
        req.setAttribute("prodotto", p);
        req.setAttribute("categorie", service.categorie());
        req.setAttribute("anteprima", anteprima(req, p.getImmagine()));
        req.setAttribute("immagineMassima", ProdottoService.IMMAGINE_MASSIMA);
        req.getRequestDispatcher("/WEB-INF/views/form.jsp").forward(req, resp);
    }

    /** Legge il form, controlla i dati e salva. In caso di errori ripropone il form. */
    private void salva(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        byte[] file;
        try {
            file = leggiFile(req);
        } catch (IllegalStateException e) {       // file oltre maxFileSize: Tomcat scarta tutto il form
            tornaElenco(req, resp, "L'immagine supera i 5 MB: prodotto non salvato.");
            return;
        }

        String testoId = req.getParameter("id");
        Prodotto p = leggiForm(req);

        // id presente ma non numerico: non deve diventare un inserimento
        if (testoId != null && !testoId.isBlank() && p.getId() == null) {
            tornaElenco(req, resp, "Prodotto non trovato.");
            return;
        }

        List<String> errori = service.valida(p, file);
        if (!errori.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("errori", errori);
            form(req, resp, p);         // ripropone il form con i valori gia' scritti
            return;
        }
        tornaElenco(req, resp, service.salva(p, file) ? "Prodotto salvato." : "Prodotto non trovato.");
    }

    /** Crea un Prodotto con i valori del form. I parametri del browser sono sempre testo e vanno convertiti. */
    private Prodotto leggiForm(HttpServletRequest req) {
        Prodotto p = new Prodotto();
        p.setId(Parametri.intero(req.getParameter("id")));
        p.setNome(testo(req, "nome"));
        p.setMarca(testo(req, "marca"));
        p.setDescrizione(testo(req, "descrizione"));
        p.setImmagine(testo(req, "immagine"));
        // Il browser manda una casella di spunta solo se e' selezionata
        p.setDisponibile(req.getParameter("disponibile") != null);
        try {
            p.setPrezzo(new BigDecimal(testo(req, "prezzo").replace(',', '.')));
        } catch (NumberFormatException e) {
            p.setPrezzo(null);          // sara' segnalato da valida()
        }
        // Accetta solo una categoria che esiste davvero. Altrimenti resta null e lo segnala valida()
        Integer categoriaId = Parametri.intero(req.getParameter("categoria"));
        service.categorie().stream()
                .filter(c -> categoriaId != null && c.getId() == categoriaId)
                .findFirst()
                .ifPresent(p::setCategoria);
        return p;
    }

    /** Il contenuto del file scelto nel form, oppure null se non e' stato scelto nessun file. */
    private byte[] leggiFile(HttpServletRequest req) throws ServletException, IOException {
        Part parte = req.getPart("file");
        return parte == null || parte.getSize() == 0 ? null : parte.getInputStream().readAllBytes();
    }

    /** Indirizzo per mostrare l'immagine attuale: le caricate stanno qui, le originali nel front-end. */
    private String anteprima(HttpServletRequest req, String immagine) {
        if (immagine == null || immagine.isBlank()) {
            return null;
        }
        String base = immagine.startsWith(Immagine.PERCORSO) ? req.getContextPath() : Configurazione.leggi("cors.origine");
        return base + "/" + immagine;
    }

    /** Il parametro senza spazi ai lati, mai null. */
    private String testo(HttpServletRequest req, String nome) {
        String valore = req.getParameter(nome);
        return valore == null ? "" : valore.trim();
    }

    /** Cerca il prodotto. Vuoto se l'id non e' un numero o non esiste. */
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
