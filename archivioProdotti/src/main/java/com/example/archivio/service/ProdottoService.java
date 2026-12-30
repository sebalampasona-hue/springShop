package com.example.archivio.service;

import com.example.archivio.dao.CategoriaDao;
import com.example.archivio.dao.ImmagineDao;
import com.example.archivio.dao.ProdottoDao;
import com.example.archivio.model.Categoria;
import com.example.archivio.model.Immagine;
import com.example.archivio.model.Prodotto;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Regole dell'applicazione: sta fra le servlet (web) e i DAO (database). */
public class ProdottoService {

    // Valore speciale usato dal front-end per "Tutte le categorie"
    public static final String TUTTE = "all";
    // Tetto ai prodotti per richiesta: l'API e' pubblica e nessuno deve poterne chiedere un milione
    private static final int LIMITE_MASSIMO = 100;
    private static final BigDecimal PREZZO_MASSIMO = new BigDecimal("99999999.99"); // NUMERIC(10,2)

    /** Dimensione massima di un'immagine caricata: 5 MB. */
    public static final int IMMAGINE_MASSIMA = 5 * 1024 * 1024;

    private final ProdottoDao prodottoDao = new ProdottoDao();
    private final CategoriaDao categoriaDao = new CategoriaDao();
    private final ImmagineDao immagineDao = new ImmagineDao();

    /** Prodotti a caso, di una categoria o di tutte. Riporta il limite richiesto tra 1 e LIMITE_MASSIMO. */
    public List<Prodotto> casuali(String categoria, int limite) {
        int n = Math.max(1, Math.min(limite, LIMITE_MASSIMO));
        return TUTTE.equals(categoria)
                ? prodottoDao.trovaCasuali(n)
                : prodottoDao.trovaCasuali(categoria, n);
    }

    /** Controlla che il codice sia nel database. "all" e' sempre valido. */
    public boolean esisteCategoria(String codice) {
        return TUTTE.equals(codice)
                || categorie().stream().anyMatch(c -> c.getCodice().equals(codice));
    }

    /** Elenco per l'amministratore. Un filtro null non viene applicato. */
    public List<Prodotto> cerca(String testo, Integer categoriaId, Boolean disponibile, String ordine) {
        return prodottoDao.cerca(testo, categoriaId, disponibile, ordine);
    }

    /** Un prodotto, per l'API di dettaglio e per il form di modifica. */
    public Optional<Prodotto> perId(int id) {
        return prodottoDao.trovaPerId(id);
    }

    /** Categorie per il menu del front-end e per il form dell'amministratore. */
    public List<Categoria> categorie() {
        return categoriaDao.trovaTutte();
    }

    /** Un'immagine caricata, per l'API che la mostra. */
    public Optional<Immagine> immagine(int id) {
        return immagineDao.trovaPerId(id);
    }

    /**
     * Inserisce il prodotto se e' nuovo, altrimenti lo aggiorna. False se non esiste piu'.
     * file: l'immagine appena caricata, oppure null per tenere quella attuale. Va chiamato dopo valida().
     * L'immagine vecchia non si cancella: gli ordini gia' fatti la mostrano ancora.
     */
    public boolean salva(Prodotto p, byte[] file) {
        if (file != null) {
            int id = immagineDao.inserisci(new Immagine(tipoImmagine(file), file));
            p.setImmagine(Immagine.PERCORSO + id);
        }
        if (p.getId() == null) {
            prodottoDao.inserisci(p);
            return true;
        }
        return prodottoDao.aggiorna(p);
    }

    /** False se il prodotto non esisteva. */
    public boolean elimina(int id) {
        return prodottoDao.elimina(id);
    }

    /** Controlla i dati del form e il file caricato (null se manca). Lista vuota = tutto corretto. */
    public List<String> valida(Prodotto p, byte[] file) {
        List<String> errori = new ArrayList<>();
        controllaTesto(errori, "Il nome", p.getNome(), 150);
        controllaTesto(errori, "La marca", p.getMarca(), 100);
        controllaTesto(errori, "La descrizione", p.getDescrizione(), 1000);
        if (file == null) {
            controllaTesto(errori, "L'immagine", p.getImmagine(), 255);
        } else if (tipoImmagine(file) == null) {
            errori.add("Il file scelto non è un'immagine JPEG, PNG, GIF o WebP.");
        }

        BigDecimal prezzo = p.getPrezzo();
        if (prezzo == null || prezzo.signum() <= 0 || prezzo.compareTo(PREZZO_MASSIMO) > 0) {
            errori.add("Il prezzo deve essere un numero maggiore di zero.");
        } else if (prezzo.stripTrailingZeros().scale() > 2) {
            // scale() = numero di decimali, senza contare gli zeri finali
            errori.add("Il prezzo può avere al massimo due decimali.");
        }
        if (p.getCategoria() == null) {
            errori.add("Scegli una categoria valida.");
        }
        return errori;
    }

    /**
     * Riconosce il tipo dai primi byte del file (la sua "firma"). Null se non e' un'immagine accettata.
     * Nome ed estensione non bastano: chiunque puo' rinominare un file qualsiasi in foto.jpg.
     */
    private static String tipoImmagine(byte[] file) {
        String inizio = new String(file, 0, Math.min(file.length, 12), StandardCharsets.ISO_8859_1);
        if (inizio.startsWith("\u00FF\u00D8\u00FF")) return "image/jpeg";
        if (inizio.startsWith("\u0089PNG")) return "image/png";
        if (inizio.startsWith("GIF8")) return "image/gif";
        if (inizio.startsWith("RIFF") && inizio.endsWith("WEBP")) return "image/webp";
        return null;
    }

    /** Aggiunge un errore se il testo e' vuoto o piu' lungo della colonna nel database. */
    private void controllaTesto(List<String> errori, String campo, String valore, int massimo) {
        if (valore == null || valore.isBlank()) {
            errori.add(campo + " è un campo obbligatorio.");
        } else if (valore.length() > massimo) {
            errori.add(campo + " può avere al massimo " + massimo + " caratteri.");
        }
    }
}
