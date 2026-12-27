package com.example.archivio.service;

import com.example.archivio.dao.CategoriaDao;
import com.example.archivio.dao.ProdottoDao;
import com.example.archivio.model.Categoria;
import com.example.archivio.model.Prodotto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Regole dell'applicazione: sta fra le servlet (web) e i DAO (database). */
public class ProdottoService {

    public static final String TUTTE = "all";
    private static final int LIMITE_MASSIMO = 100;
    private static final BigDecimal PREZZO_MASSIMO = new BigDecimal("99999999.99"); // NUMERIC(10,2)

    private final ProdottoDao prodottoDao = new ProdottoDao();
    private final CategoriaDao categoriaDao = new CategoriaDao();

    public List<Prodotto> casuali(String categoria, int limite) {
        int n = Math.max(1, Math.min(limite, LIMITE_MASSIMO));
        return TUTTE.equals(categoria)
                ? prodottoDao.trovaCasuali(n)
                : prodottoDao.trovaCasuali(categoria, n);
    }

    public boolean esisteCategoria(String codice) {
        return TUTTE.equals(codice)
                || categorie().stream().anyMatch(c -> c.getCodice().equals(codice));
    }

    public List<Prodotto> tutti() {
        return prodottoDao.trovaTutti();
    }

    public Optional<Prodotto> perId(int id) {
        return prodottoDao.trovaPerId(id);
    }

    public List<Categoria> categorie() {
        return categoriaDao.trovaTutte();
    }

    /** Inserisce il prodotto se e' nuovo, altrimenti lo aggiorna. False se non esiste piu'. */
    public boolean salva(Prodotto p) {
        if (p.getId() == null) {
            prodottoDao.inserisci(p);
            return true;
        }
        return prodottoDao.aggiorna(p);
    }

    public boolean elimina(int id) {
        return prodottoDao.elimina(id);
    }

    /** Controlla i dati del form. Lista vuota = tutto corretto. */
    public List<String> valida(Prodotto p) {
        List<String> errori = new ArrayList<>();
        controllaTesto(errori, "Il nome", p.getNome(), 150);
        controllaTesto(errori, "La marca", p.getMarca(), 100);
        controllaTesto(errori, "La descrizione", p.getDescrizione(), 1000);
        controllaTesto(errori, "L'immagine", p.getImmagine(), 255);

        BigDecimal prezzo = p.getPrezzo();
        if (prezzo == null || prezzo.signum() <= 0 || prezzo.compareTo(PREZZO_MASSIMO) > 0) {
            errori.add("Il prezzo deve essere un numero maggiore di zero.");
        } else if (prezzo.stripTrailingZeros().scale() > 2) {
            errori.add("Il prezzo può avere al massimo due decimali.");
        }
        if (p.getCategoria() == null) {
            errori.add("Scegli una categoria valida.");
        }
        return errori;
    }

    private void controllaTesto(List<String> errori, String campo, String valore, int massimo) {
        if (valore == null || valore.isBlank()) {
            errori.add(campo + " è un campo obbligatorio.");
        } else if (valore.length() > massimo) {
            errori.add(campo + " può avere al massimo " + massimo + " caratteri.");
        }
    }
}
