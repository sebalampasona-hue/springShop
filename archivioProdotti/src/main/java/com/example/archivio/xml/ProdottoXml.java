package com.example.archivio.xml;

import com.example.archivio.model.Categoria;
import com.example.archivio.model.Immagine;
import com.example.archivio.model.Prodotto;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.StringWriter;
import java.util.List;

/**
 * Genera l'XML nel formato del primo rilascio (prodotti.xsd).
 * XMLStreamWriter converte da solo i caratteri speciali come & e <.
 */
public final class ProdottoXml {

    private static final XMLOutputFactory FACTORY = XMLOutputFactory.newInstance();

    // Costruttore privato: solo metodi static
    private ProdottoXml() {
    }

    /** Lista di prodotti: la radice e' prodotti, con la categoria come attributo. */
    public static String prodotti(String categoria, List<Prodotto> lista, String base) throws XMLStreamException {
        StringWriter testo = new StringWriter();
        XMLStreamWriter w = FACTORY.createXMLStreamWriter(testo);
        w.writeStartDocument("UTF-8", "1.0");
        w.writeStartElement("prodotti");
        w.writeAttribute("categoria", categoria);
        for (Prodotto p : lista) {
            w.writeStartElement("prodotto");
            elemento(w, "id", String.valueOf(p.getId()));
            elemento(w, "nome", p.getNome());
            elemento(w, "descrizione", p.getDescrizione());
            elemento(w, "prezzo", p.getPrezzo().toPlainString());
            elemento(w, "marca", p.getMarca());
            elemento(w, "immagine", indirizzoImmagine(p.getImmagine(), base));
            elemento(w, "disponibilita", p.isDisponibile() ? "Disponibile" : "Non disponibile");
            w.writeEndElement();
        }
        w.writeEndElement();
        w.writeEndDocument();
        w.close();
        return testo.toString();
    }

    /** Lista delle categorie, per il menu del front-end. */
    public static String categorie(List<Categoria> lista) throws XMLStreamException {
        StringWriter testo = new StringWriter();
        XMLStreamWriter w = FACTORY.createXMLStreamWriter(testo);
        w.writeStartDocument("UTF-8", "1.0");
        w.writeStartElement("categorie");
        for (Categoria c : lista) {
            w.writeStartElement("categoria");
            elemento(w, "codice", c.getCodice());
            elemento(w, "nome", c.getNome());
            w.writeEndElement();
        }
        w.writeEndElement();
        w.writeEndDocument();
        w.close();
        return testo.toString();
    }

    /** Messaggio di errore: errore, con dentro messaggio. */
    public static String errore(String messaggio) throws XMLStreamException {
        StringWriter testo = new StringWriter();
        XMLStreamWriter w = FACTORY.createXMLStreamWriter(testo);
        w.writeStartDocument("UTF-8", "1.0");
        w.writeStartElement("errore");
        elemento(w, "messaggio", messaggio);
        w.writeEndElement();
        w.writeEndDocument();
        w.close();
        return testo.toString();
    }

    /**
     * Le immagini caricate stanno in questo servizio: serve l'indirizzo completo, altrimenti il browser
     * le cercherebbe nel front-end. Quelle originali (images/...) stanno nel front-end e restano cosi'.
     */
    private static String indirizzoImmagine(String immagine, String base) {
        return immagine.startsWith(Immagine.PERCORSO) ? base + "/" + immagine : immagine;
    }

    /** Scrive un tag con il suo testo: apre, scrive, chiude. */
    private static void elemento(XMLStreamWriter w, String nome, String valore) throws XMLStreamException {
        w.writeStartElement(nome);
        w.writeCharacters(valore);
        w.writeEndElement();
    }
}
