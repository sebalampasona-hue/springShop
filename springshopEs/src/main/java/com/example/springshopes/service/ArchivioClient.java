package com.example.springshopes.service;

import com.example.springshopes.model.ProdottoArchivio;
import com.example.springshopes.xml.ProdottoXmlLettore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;

/** Unico punto in cui questo servizio parla con l'archivio prodotti: solo via HTTP, mai col suo database. */
@Component
public class ArchivioClient {

    private final RestClient rest;

    public ArchivioClient(@Value("${archivio.url}") String url) {
        // Tempi massimi: se l'archivio non risponde, il negozio non resta bloccato
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.rest = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    public ProdottoArchivio trovaProdotto(int id) {
        try {
            String xml = rest.get().uri("/api/prodotti/{id}", id).retrieve().body(String.class);
            return ProdottoXmlLettore.leggi(xml);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NonTrovatoException("Il prodotto non è più in vendita.");
        } catch (RestClientException | IllegalArgumentException e) {
            throw new ArchivioNonDisponibileException(e);
        }
    }
}
