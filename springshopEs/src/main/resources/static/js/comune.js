/*
 comune.js: funzioni condivise. Ogni pagina lo carica PRIMA del proprio script, che cosi' puo' usarle.
*/
// Funzioni usate da tutte le pagine

// Indirizzo dell'archivio prodotti (secondo servizio)
var ARCHIVIO_URL = 'http://localhost:8081/archivioProdotti/api';

// Converte i caratteri speciali: un nome come "<b>" viene mostrato come testo e non eseguito come HTML
function esc(testo) {
    return $('<div>').text(testo).html().replace(/"/g, '&quot;');
}

// Scrive un numero come prezzo con due decimali: 25 -> "€ 25.00"
function euro(numero) {
    return '€ ' + numero.toFixed(2);
}

// Messaggio temporaneo in basso, al posto degli alert(). tipo: 'ok' oppure 'errore'
function mostraMessaggio(testo, tipo) {
    // Il riquadro viene creato solo la prima volta, poi si riusa
    var box = $('#messaggio');
    if (box.length === 0) {
        box = $('<div id="messaggio" role="status"></div>').appendTo('body');
    }
    // Annulla il timer del messaggio precedente, altrimenti nasconderebbe in anticipo quello nuovo (dura 5 secondi)
    clearTimeout(box.data('timer'));
    box.text(testo).attr('class', 'visibile ' + tipo);
    box.data('timer', setTimeout(function() { box.removeClass('visibile'); }, 5000));
}

// Ricava il messaggio dalla risposta <errore><messaggio>...</messaggio></errore> del backend
function testoErrore(xhr) {
    // status 0 = nessuna risposta: il servizio e' spento o irraggiungibile
    if (xhr.status === 0) {
        return 'Servizio non raggiungibile. Riprova più tardi.';
    }
    return $(xhr.responseXML).find('messaggio').text() || 'Si è verificato un errore. Riprova più tardi.';
}

// Mostra in basso l'errore di una richiesta fallita. Si usa dentro .fail(...)
function mostraErrore(xhr) {
    mostraMessaggio(testoErrore(xhr), 'errore');
}

// Legge gli <elemento> del carrello o di un ordine (hanno lo stesso formato)
function estraiElementi(xml) {
    // map crea un oggetto per ogni <elemento>, .get() trasforma il risultato in un normale array.
    // parseFloat e parseInt servono perche' nell'XML i numeri sono testo
    return $(xml).find('elemento').map(function() {
        return {
            id: $(this).find('idProdotto').text(),
            nome: $(this).find('nome').text(),
            prezzo: parseFloat($(this).find('prezzoUnitario').text()),
            quantita: parseInt($(this).find('quantita').text(), 10),
            immagine: $(this).find('immagine').text(),
            marca: $(this).find('marca').text(),              // solo negli ordini
            descrizione: $(this).find('descrizione').text()   // solo negli ordini
        };
    }).get();
}

// Aggiorna il numerino sull'icona del carrello
function aggiornaBadge(xml) {
    // Somma le quantita': 2 libri + 1 tablet = 3
    var totale = 0;
    estraiElementi(xml).forEach(function(e) { totale += e.quantita; });
    $('#countArticoli').text(totale);
}

/*il frontend chiede al backend tramite api il carrello .
Il service CarrelloService.contenuto() del primo servizio (Spring Boot) effettua poi la ricerca su db in base allo user */
function caricaBadge() {
    $.get('api/carrello', aggiornaBadge, 'xml').fail(mostraErrore);
}

// Il backend chiede nome e prezzo all'archivio: qui basta l'id
/* Usata dal catalogo (prodotti.js) e dallo storico (ordini.js).
   Manda POST api/carrello/elementi con idProdotto; il pulsante resta disattivato finche' non arriva la risposta.
   .done = andata bene, .fail = errore, .always = in ogni caso */
function aggiungiAlCarrello(id, nome, pulsante) {
    pulsante.prop('disabled', true);
    $.ajax({ url: 'api/carrello/elementi', method: 'POST', data: { idProdotto: id }, dataType: 'xml' })
        .done(function(xml) {
            aggiornaBadge(xml);
            mostraMessaggio('"' + nome + '" aggiunto al carrello.', 'ok');
        })
        .fail(mostraErrore)
        .always(function() { pulsante.prop('disabled', false); });
}
