package com.example.springshopes.xml;

import com.example.springshopes.model.ElementoCarrello;
import com.example.springshopes.model.Ordine;
import com.example.springshopes.model.RigaOrdine;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Genera le risposte XML: carrello (carrello.xsd), ordine (ordine.xsd), elenco ordini ed errori. */
public final class NegozioXml {

    private static final XMLOutputFactory FACTORY = XMLOutputFactory.newInstance();

    private NegozioXml() {
    }

    public static String carrello(List<ElementoCarrello> elementi) {
        return documento("carrello", w -> {
            for (ElementoCarrello e : elementi) {
                w.writeStartElement("elemento");
                datiComuni(w, e.getProdottoId(), e.getNome(), e.getPrezzoUnitario(), e.getQuantita(), e.getImmagine());
                w.writeEndElement();
            }
        });
    }

    /** Stesso formato del carrello, con in piu' marca e descrizione. */
    public static String ordine(Ordine o) {
        return documento("ordine", w -> {
            attributi(w, o);
            for (RigaOrdine r : o.getRighe()) {
                w.writeStartElement("elemento");
                datiComuni(w, r.getProdottoId(), r.getNome(), r.getPrezzoUnitario(), r.getQuantita(), r.getImmagine());
                elemento(w, "marca", r.getMarca());
                elemento(w, "descrizione", r.getDescrizione());
                w.writeEndElement();
            }
        });
    }

    public static String ordini(List<Ordine> ordini) {
        return documento("ordini", w -> {
            for (Ordine o : ordini) {
                w.writeStartElement("ordine");
                attributi(w, o);
                w.writeEndElement();
            }
        });
    }

    public static String errore(String messaggio) {
        return documento("errore", w -> elemento(w, "messaggio", messaggio));
    }

    // ---- metodi di supporto ----

    /** Il contenuto da scrivere dentro l'elemento principale. */
    private interface Contenuto {
        void scrivi(XMLStreamWriter w) throws XMLStreamException;
    }

    private static String documento(String radice, Contenuto contenuto) {
        try {
            StringWriter testo = new StringWriter();
            XMLStreamWriter w = FACTORY.createXMLStreamWriter(testo);
            w.writeStartDocument("UTF-8", "1.0");
            w.writeStartElement(radice);
            contenuto.scrivi(w);
            w.writeEndElement();
            w.writeEndDocument();
            w.close();
            return testo.toString();
        } catch (XMLStreamException e) {
            throw new IllegalStateException("Errore nella generazione dell'XML", e);
        }
    }

    private static void attributi(XMLStreamWriter w, Ordine o) throws XMLStreamException {
        w.writeAttribute("id", String.valueOf(o.getId()));
        w.writeAttribute("data", o.getCreatoIl().truncatedTo(ChronoUnit.SECONDS).toString());
        w.writeAttribute("totale", o.getTotale().toPlainString());
        w.writeAttribute("stato", o.getStato().name());
    }

    private static void datiComuni(XMLStreamWriter w, int idProdotto, String nome, BigDecimal prezzo,
                                   int quantita, String immagine) throws XMLStreamException {
        elemento(w, "idProdotto", String.valueOf(idProdotto));
        elemento(w, "nome", nome);
        elemento(w, "prezzoUnitario", prezzo.toPlainString());
        elemento(w, "quantita", String.valueOf(quantita));
        elemento(w, "immagine", immagine);
    }

    private static void elemento(XMLStreamWriter w, String nome, String valore) throws XMLStreamException {
        w.writeStartElement(nome);
        w.writeCharacters(valore);
        w.writeEndElement();
    }
}
