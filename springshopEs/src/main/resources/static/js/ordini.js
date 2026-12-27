$(document).ready(function() {

    caricaBadge();

    $.get('api/ordini', function(xml) {

        var ordini = $(xml).find('ordine');

        if (ordini.length === 0) {
            $('#listaOrdini').html('<p>Non hai ancora fatto ordini. <a href="index.html">Vai al catalogo</a></p>');
            return;
        }

        $('#listaOrdini').empty();
        ordini.each(function() {
            var id = $(this).attr('id');
            var data = new Date($(this).attr('data')).toLocaleString('it-IT', { dateStyle: 'long', timeStyle: 'short' });
            $('#listaOrdini').append(`
                <section class="ordine" data-id="${esc(id)}">
                    <div class="ordine-testata">
                        <div>
                            <h3>Ordine n. ${esc(id)}</h3>
                            <p>${esc(data)}</p>
                        </div>
                        <strong>${euro(parseFloat($(this).attr('totale')))}</strong>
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

        function apri(aperto) {
            dettagli.prop('hidden', !aperto);
            pulsante.text(aperto ? 'Nascondi dettagli' : 'Vedi dettagli').attr('aria-expanded', aperto);
        }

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

    $(document).on('click', '.btn-riacquista', function() {
        var prodotto = $(this).closest('.ordine-prodotto');
        aggiungiAlCarrello(prodotto.data('id'), prodotto.find('h4').text(), $(this));
    });

});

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
