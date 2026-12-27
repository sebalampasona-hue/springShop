package com.example.springshopes.xml;

import com.example.springshopes.model.ProdottoArchivio;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.math.BigDecimal;

/** Legge la risposta XML dell'archivio per un singolo prodotto. */
public final class ProdottoXmlLettore {

    private ProdottoXmlLettore() {
    }

    public static ProdottoArchivio leggi(String xml) {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            // Vieta i DOCTYPE: protegge dagli attacchi XXE
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Document doc = f.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
            Element p = (Element) doc.getElementsByTagName("prodotto").item(0);
            return new ProdottoArchivio(
                    Integer.parseInt(testo(p, "id")),
                    testo(p, "nome"),
                    testo(p, "descrizione"),
                    new BigDecimal(testo(p, "prezzo")),
                    testo(p, "marca"),
                    testo(p, "immagine"),
                    "Disponibile".equals(testo(p, "disponibilita")));
        } catch (Exception e) {
            throw new IllegalArgumentException("Risposta dell'archivio non valida", e);
        }
    }

    private static String testo(Element padre, String nome) {
        return padre.getElementsByTagName(nome).item(0).getTextContent();
    }
}
