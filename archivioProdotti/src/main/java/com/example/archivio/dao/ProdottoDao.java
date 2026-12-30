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

    // Parte comune a tutte le letture. Gli alias cat_... distinguono id e nome della categoria da quelli del prodotto
    private static final String SELECT = """
            SELECT p.id, p.nome, p.descrizione, p.prezzo, p.marca, p.immagine, p.disponibile,
                   c.id AS cat_id, c.codice AS cat_codice, c.nome AS cat_nome
            FROM prodotto p
            JOIN categoria c ON c.id = p.categoria_id
            """;

    /**
     * Elenco dell'amministratore con i filtri scelti. Un filtro vuoto o null non viene applicato:
     * la query si costruisce a pezzi, aggiungendo una condizione solo se serve.
     */
    public List<Prodotto> cerca(String testo, Integer categoriaId, Boolean disponibile, String ordine) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE TRUE");   // cosi' ogni filtro inizia con AND
        List<Object> parametri = new ArrayList<>();

        if (testo != null && !testo.isBlank()) {
            // ILIKE = LIKE senza distinguere maiuscole e minuscole. % e _ scritti dall'utente valgono come testo
            String modello = "%" + testo.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            sql.append(" AND (p.nome ILIKE ? OR p.marca ILIKE ? OR p.descrizione ILIKE ?)");
            parametri.addAll(List.of(modello, modello, modello));
        }
        if (categoriaId != null) {
            sql.append(" AND c.id = ?");
            parametri.add(categoriaId);
        }
        if (disponibile != null) {
            sql.append(" AND p.disponibile = ?");
            parametri.add(disponibile);
        }
        sql.append(" ORDER BY ").append(colonnaOrdine(ordine));
        return leggiLista(sql.toString(), parametri.toArray());
    }

    /**
     * Una colonna non si puo' passare con "?". Per evitare la SQL injection il testo del browser
     * non entra mai nella query: serve solo a scegliere una di queste stringhe scritte da noi.
     */
    private String colonnaOrdine(String ordine) {
        return switch (ordine == null ? "" : ordine) {
            case "nome" -> "p.nome, p.id";
            case "prezzoCrescente" -> "p.prezzo, p.nome";
            case "prezzoDecrescente" -> "p.prezzo DESC, p.nome";
            case "recenti" -> "p.modificato_il DESC, p.id DESC";
            default -> "c.nome, p.nome";
        };
    }

    /** Prodotti a caso fra tutte le categorie. */
    public List<Prodotto> trovaCasuali(int limite) {
        return leggiLista(SELECT + " ORDER BY RANDOM() LIMIT ?", limite);
    }

    /** Prodotti a caso di una sola categoria. */
    public List<Prodotto> trovaCasuali(String codiceCategoria, int limite) {
        return leggiLista(SELECT + " WHERE c.codice = ? ORDER BY RANDOM() LIMIT ?", codiceCategoria, limite);
    }

    /** Un prodotto. Optional vuoto se l'id non esiste. */
    public Optional<Prodotto> trovaPerId(int id) {
        return leggiLista(SELECT + " WHERE p.id = ?", id).stream().findFirst();
    }

    /** Inserisce un prodotto nuovo: l'id lo assegna il database. */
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

    /** Esegue una SELECT e trasforma ogni riga in un Prodotto. Object... = zero o piu' valori per i "?". */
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

    /** Sostituisce i "?" della query con i valori, nell'ordine. */
    private void impostaParametri(PreparedStatement ps, Object... parametri) throws SQLException {
        for (int i = 0; i < parametri.length; i++) {
            ps.setObject(i + 1, parametri[i]);   // in JDBC i parametri partono da 1
        }
    }

    /** Trasforma la riga corrente del risultato in un oggetto Prodotto, con la sua Categoria. */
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
