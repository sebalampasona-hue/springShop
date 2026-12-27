package com.example.archivio.dao;

import com.example.archivio.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDao {

    public List<Categoria> trovaTutte() {
        String sql = "SELECT id, codice, nome FROM categoria ORDER BY nome";

        try (Connection con = Database.apri();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Categoria> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new Categoria(rs.getInt("id"), rs.getString("codice"), rs.getString("nome")));
            }
            return lista;
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella lettura delle categorie", e);
        }
    }
}
