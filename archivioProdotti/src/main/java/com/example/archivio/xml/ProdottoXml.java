package com.example.archivio.xml;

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

    private ProdottoXml() {
    }

    public static String prodotti(String categoria, List<Prodotto> lista) throws XMLStreamException {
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
            elemento(w, "immagine", p.getImmagine());
            elemento(w, "disponibilita", p.isDisponibile() ? "Disponibile" : "Non disponibile");
            w.writeEndElement();
        }
        w.writeEndElement();
        w.writeEndDocument();
        w.close();
        return testo.toString();
    }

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

    private static void elemento(XMLStreamWriter w, String nome, String valore) throws XMLStreamException {
        w.writeStartElement(nome);
        w.writeCharacters(valore);
        w.writeEndElement();
    }
}
