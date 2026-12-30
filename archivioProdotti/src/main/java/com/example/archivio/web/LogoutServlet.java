package com.example.archivio.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/** Logout: invalida la sessione, quindi loggedIn sparisce. Usa POST perche' cambia lo stato sul server. */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // false = se la sessione non c'e' non la crea
        HttpSession sessione = req.getSession(false);
        if (sessione != null) {
            sessione.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
