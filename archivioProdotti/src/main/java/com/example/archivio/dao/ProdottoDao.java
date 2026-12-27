package com.example.archivio.dao;

import com.example.archivio.model.Categoria;
import com.example.archivio.model.Prodotto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Tutte le query SQL sui prodotti.
 * I valori passano sempre dai "?" del PreparedStatement: evita la SQL injection.
 */
public class ProdottoDao {

    private static final String SELECT = """
            SELECT p.id, p.nome, p.descrizione, p.prezzo, p.marca, p.immagine, p.disponibile,
                   c.id AS cat_id, c.codice AS cat_codice, c.nome AS cat_nome
            FROM prodotto p
            JOIN categoria c ON c.id = p.categoria_id
            """;

    public List<Prodotto> trovaTutti() {
        return leggiLista(SELECT + " ORDER BY c.nome, p.nome");
    }

    /** Prodotti a caso fra tutte le categorie. */
    public List<Prodotto> trovaCasuali(int limite) {
        return leggiLista(SELECT + " ORDER BY RANDOM() LIMIT ?", limite);
    }

    /** Prodotti a caso di una sola categoria. */
    public List<Prodotto> trovaCasuali(String codiceCategoria, int limite) {
        return leggiLista(SELECT + " WHERE c.codice = ? ORDER BY RANDOM() LIMIT ?", codiceCategoria, limite);
    }

    public Optional<Prodotto> trovaPerId(int id) {
        return leggiLista(SELECT + " WHERE p.id = ?", id).stream().findFirst();
    }

    public void inserisci(Prodotto p) {
        esegui("""
                INSERT INTO prodotto (nome, descrizione, prezzo, marca, immagine, disponibile, categoria_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                p.getNome(), p.getDescrizione(), p.getPrezzo(), p.getMarca(), p.getImmagine(),
                p.isDisponibile(), p.getCategoria().getId());
    }

    /** Restituisce false se il prodotto non esiste piu'. */
    public boolean aggiorna(Prodotto p) {
        return esegui("""
                UPDATE prodotto
                SET nome = ?, descrizione = ?, prezzo = ?, marca = ?, immagine = ?,
                    disponibile = ?, categoria_id = ?, modificato_il = CURRENT_TIMESTAMP
                WHERE id = ?
                """,
                p.getNome(), p.getDescrizione(), p.getPrezzo(), p.getMarca(), p.getImmagine(),
                p.isDisponibile(), p.getCategoria().getId(), p.getId()) > 0;
    }

    /** Restituisce false se il prodotto non esisteva. */
    public boolean elimina(int id) {
        return esegui("DELETE FROM prodotto WHERE id = ?", id) > 0;
    }

    // ---- metodi di supporto ----

    private List<Prodotto> leggiLista(String sql, Object... parametri) {
        try (Connection con = Database.apri();
             PreparedStatement ps = con.prepareStatement(sql)) {

            impostaParametri(ps, parametri);
            try (ResultSet rs = ps.executeQuery()) {
                List<Prodotto> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leggiRiga(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella lettura dei prodotti", e);
        }
    }

    /** Esegue INSERT/UPDATE/DELETE e restituisce il numero di righe modificate. */
    private int esegui(String sql, Object... parametri) {
        try (Connection con = Database.apri();
             PreparedStatement ps = con.prepareStatement(sql)) {

            impostaParametri(ps, parametri);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella modifica dei prodotti", e);
        }
    }

    private void impostaParametri(PreparedStatement ps, Object... parametri) throws SQLException {
        for (int i = 0; i < parametri.length; i++) {
            ps.setObject(i + 1, parametri[i]);   // in JDBC i parametri partono da 1
        }
    }

    private Prodotto leggiRiga(ResultSet rs) throws SQLException {
        Prodotto p = new Prodotto();
        p.setId(rs.getInt("id"));
        p.setNome(rs.getString("nome"));
        p.setDescrizione(rs.getString("descrizione"));
        p.setPrezzo(rs.getBigDecimal("prezzo"));
        p.setMarca(rs.getString("marca"));
        p.setImmagine(rs.getString("immagine"));
        p.setDisponibile(rs.getBoolean("disponibile"));
        p.setCategoria(new Categoria(rs.getInt("cat_id"), rs.getString("cat_codice"), rs.getString("cat_nome")));
        return p;
    }
}
