package com.example.archivio.web;

import com.example.archivio.config.Configurazione;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Login dell'amministratore: GET mostra il form, POST controlla le credenziali. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    /** forward: la JSP viene eseguita sul server, l'indirizzo nel browser resta /login. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    /** Se le credenziali sono giuste mette loggedIn nella sessione, altrimenti risponde 401 e ripropone il form. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Le credenziali giuste stanno in config.properties, non nel codice
        boolean corretto = Configurazione.leggi("admin.user").equals(req.getParameter("user"))
                && Configurazione.leggi("admin.password").equals(req.getParameter("password"));

        if (!corretto) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            req.setAttribute("errore", "Utente o password non corretti.");
            doGet(req, resp);
            return;
        }

        req.getSession();              // crea la sessione se manca
        req.changeSessionId();         // nuovo id dopo il login: evita la session fixation
        req.getSession().setAttribute("loggedIn", true);
        // redirect: il browser fa una nuova richiesta, cosi' ricaricando la pagina non si rimanda la password
        resp.sendRedirect(req.getContextPath() + "/admin/prodotti");
    }
}
