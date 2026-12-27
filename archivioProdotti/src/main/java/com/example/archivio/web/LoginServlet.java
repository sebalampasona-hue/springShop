package com.example.archivio.web;

import com.example.archivio.config.Configurazione;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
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
        resp.sendRedirect(req.getContextPath() + "/admin/prodotti");
    }
}
