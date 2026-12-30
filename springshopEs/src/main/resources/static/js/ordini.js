/*
 ordini.js: fa funzionare ordini.html, lo storico degli ordini.
 Prima carica l'elenco (GET api/ordini), poi i prodotti di un ordine solo quando si apre (GET api/ordini/12).
*/
$(document).ready(function() {

    // Numerino del carrello (funzione di comune.js)
    caricaBadge();

    // Elenco di tutti gli ordini, dal piu' recente
    $.get('api/ordini', function(xml) {

        var ordini = $(xml).find('ordine');

        if (ordini.length === 0) {
            $('#listaOrdini').html('<p>Non hai ancora fatto ordini. <a href="index.html">Vai al catalogo</a></p>');
            return;
        }

        $('#listaOrdini').empty();
        // Per ogni ordine crea un riquadro con numero, data e totale. I dettagli nascono vuoti e nascosti (hidden)
        ordini.each(function() {
            var id = $(this).attr('id');
            // Trasforma la data dell'XML nel formato italiano
            var data = new Date($(this).attr('data')).toLocaleString('it-IT', { dateStyle: 'long', timeStyle: 'short' });
            $('#listaOrdini').append(`
                <section class="ordine" data-id="${esc(id)}">
                    <div class="ordine-testata">
                        <div>
                            <h3>Ordine n. ${esc(id)}</h3>
                            <p>${esc(data)}</p>
                        </div>
                        <strong>${euro(parseFloat($(this).attr('totale')))}</strong>
                        ${pulsanteAnnulla($(this).attr('stato'))}
                        <button class="btn-ordine" aria-expanded="false">Vedi dettagli</button>
                    </div>
                    <div class="ordine-dettagli" hidden></div>
                </section>
            `);
        });

    }, 'xml').fail(function(xhr) {
        $('#listaOrdini').html('<p>' + esc(testoErrore(xhr)) + '</p>');
    });

    // Apre e chiude i dettagli. I prodotti si chiedono al backend solo la prima volta
    $(document).on('click', '.btn-ordine', function() {
        var pulsante = $(this);
        var ordine = pulsante.closest('.ordine');
        var dettagli = ordine.find('.ordine-dettagli');

        // true = mostra i dettagli, false = li nasconde. Cambia anche la scritta del pulsante
        function apri(aperto) {
            dettagli.prop('hidden', !aperto);
            pulsante.text(aperto ? 'Nascondi dettagli' : 'Vedi dettagli').attr('aria-expanded', aperto);
        }

        // Tre casi: gia' aperti -> chiudi; gia' caricati -> riapri; mai caricati -> chiedili al backend
        if (!dettagli.prop('hidden')) {
            apri(false);
        } else if (dettagli.children().length > 0) {
            apri(true);
        } else {
            pulsante.prop('disabled', true);
            $.get('api/ordini/' + ordine.data('id'), function(xml) {
                dettagli.html(estraiElementi(xml).map(rigaProdotto).join(''));
                apri(true);
            }, 'xml').fail(mostraErrore).always(function() { pulsante.prop('disabled', false); });
        }
    });

    /* Annulla un ordine dopo la conferma dell'utente: POST api/ordini/12/annulla.
    L'ordine non sparisce: al posto del pulsante compare la scritta "Annullato" */
    $(document).on('click', '.btn-annulla', function() {
        var pulsante = $(this);
        var id = pulsante.closest('.ordine').data('id');

        if (!confirm('Vuoi davvero annullare l\'ordine n. ' + id + '?')) {
            return;
        }

        pulsante.prop('disabled', true);
        $.ajax({ url: 'api/ordini/' + id + '/annulla', method: 'POST', dataType: 'xml' })
            .done(function(xml) {
                pulsante.replaceWith(pulsanteAnnulla($(xml).find('ordine').attr('stato')));
                mostraMessaggio('Ordine n. ' + id + ' annullato.', 'ok');
            })
            .fail(function(xhr) {
                mostraErrore(xhr);
                pulsante.prop('disabled', false);
            });
    });

    // Rimette nel carrello un prodotto di un vecchio ordine, con la stessa funzione del catalogo
    $(document).on('click', '.btn-riacquista', function() {
        var prodotto = $(this).closest('.ordine-prodotto');
        aggiungiAlCarrello(prodotto.data('id'), prodotto.find('h4').text(), $(this));
    });

});

// Pulsante "Annulla ordine", oppure la scritta "Annullato" se l'ordine lo e' gia'
function pulsanteAnnulla(stato) {
    if (stato === 'ANNULLATO') {
        return '<span class="stato-annullato">Annullato</span>';
    }
    // FUNZIONE PREDISPOSTA, NON ATTIVA: per attivarla togliere il commento alla riga seguente
    // return '<button class="btn-annulla">Annulla ordine</button>';
    return '';
}

// Restituisce l'HTML di un prodotto dell'ordine: immagine, nome, marca, descrizione e quantita' x prezzo
function rigaProdotto(e) {
    return `
        <div class="ordine-prodotto" data-id="${esc(e.id)}">
            <img src="${esc(e.immagine)}" alt="${esc(e.nome)}">
            <div class="ordine-testo">
                <h4>${esc(e.nome)}</h4>
                <p>${esc(e.marca)}</p>
                <p>${esc(e.descrizione)}</p>
                <p>${e.quantita} × ${euro(e.prezzo)} = <strong>${euro(e.quantita * e.prezzo)}</strong></p>
            </div>
            <button class="btn-carrello btn-riacquista">Aggiungi al carrello</button>
        </div>
    `;
}
