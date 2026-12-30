package com.example.archivio.dao;

import com.example.archivio.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO (Data Access Object) delle categorie: contiene l'SQL che legge la tabella categoria. */
public class CategoriaDao {

    /** Tutte le categorie in ordine alfabetico. Le usano l'API /api/categorie e il form dell'amministratore. */
    public List<Categoria> trovaTutte() {
        String sql = "SELECT id, codice, nome FROM categoria ORDER BY nome";

        // try-with-resources: connessione, query e risultato vengono chiusi sempre, anche in caso di errore
        try (Connection con = Database.apri();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Categoria> lista = new ArrayList<>();
            // rs.next() passa alla riga successiva e restituisce false quando sono finite
            while (rs.next()) {
                lista.add(new Categoria(rs.getInt("id"), rs.getString("codice"), rs.getString("nome")));
            }
            return lista;
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella lettura delle categorie", e);
        }
    }
}
