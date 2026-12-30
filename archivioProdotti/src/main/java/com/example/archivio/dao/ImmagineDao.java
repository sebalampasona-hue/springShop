package com.example.archivio.dao;

import com.example.archivio.model.Immagine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Query sulle immagini caricate dall'amministratore. Il file sta nel database, in una colonna BYTEA. */
public class ImmagineDao {

    /** Salva l'immagine e restituisce l'id assegnato dal database (RETURNING). */
    public int inserisci(Immagine immagine) {
        String sql = "INSERT INTO immagine (tipo, dati) VALUES (?, ?) RETURNING id";
        try (Connection con = Database.apri();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, immagine.tipo());
            ps.setBytes(2, immagine.dati());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel salvataggio dell'immagine", e);
        }
    }

    /** Un'immagine. Optional vuoto se l'id non esiste. */
    public Optional<Immagine> trovaPerId(int id) {
        String sql = "SELECT tipo, dati FROM immagine WHERE id = ?";
        try (Connection con = Database.apri();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new Immagine(rs.getString("tipo"), rs.getBytes("dati")))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella lettura dell'immagine", e);
        }
    }
}
