// Funzioni usate da tutte le pagine

// Indirizzo dell'archivio prodotti (secondo servizio)
var ARCHIVIO_URL = 'http://localhost:8081/archivioProdotti/api/prodotti';

// Converte i caratteri speciali: un nome come "<b>" viene mostrato come testo e non eseguito come HTML
function esc(testo) {
    return $('<div>').text(testo).html().replace(/"/g, '&quot;');
}

function euro(numero) {
    return '€ ' + numero.toFixed(2);
}

// Messaggio temporaneo in basso, al posto degli alert(). tipo: 'ok' oppure 'errore'
function mostraMessaggio(testo, tipo) {
    var box = $('#messaggio');
    if (box.length === 0) {
        box = $('<div id="messaggio" role="status"></div>').appendTo('body');
    }
    clearTimeout(box.data('timer'));
    box.text(testo).attr('class', 'visibile ' + tipo);
    box.data('timer', setTimeout(function() { box.removeClass('visibile'); }, 5000));
}

// Ricava il messaggio dalla risposta <errore><messaggio>...</messaggio></errore> del backend
function testoErrore(xhr) {
    if (xhr.status === 0) {
        return 'Servizio non raggiungibile. Riprova più tardi.';
    }
    return $(xhr.responseXML).find('messaggio').text() || 'Si è verificato un errore. Riprova più tardi.';
}

function mostraErrore(xhr) {
    mostraMessaggio(testoErrore(xhr), 'errore');
}

// Legge gli <elemento> del carrello o di un ordine (hanno lo stesso formato)
function estraiElementi(xml) {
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
    var totale = 0;
    estraiElementi(xml).forEach(function(e) { totale += e.quantita; });
    $('#countArticoli').text(totale);
}

function caricaBadge() {
    $.get('api/carrello', aggiornaBadge, 'xml').fail(mostraErrore);
}

// Il backend chiede nome e prezzo all'archivio: qui basta l'id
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
