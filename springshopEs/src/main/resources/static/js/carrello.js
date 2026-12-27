$(document).ready(function() {

    var carrello = [];

    $.get('api/carrello', aggiornaPagina, 'xml').fail(function(xhr) {
        $('#oggettiCarello').html(
            '<tr><td colspan="6" style="text-align:center;">' + esc(testoErrore(xhr)) + '</td></tr>'
        );
        $('#buttonProcedi').prop('disabled', true);
    });

    // Il backend risponde sempre con il carrello aggiornato: lo rileggo e ridisegno la tabella
    function aggiornaPagina(xml) {
        carrello = estraiElementi(xml);
        mostraCarrello(carrello);
        aggiornaTotali();
        $('#buttonProcedi').prop('disabled', carrello.length === 0);
    }

    // Invia una modifica al backend. Se fallisce, rimette a video i valori precedenti
    function inviaModifica(metodo, id, dati) {
        $('#tabellaCarrello').find('button, input').prop('disabled', true);   // evita doppi clic
        $.ajax({ url: 'api/carrello/elementi/' + id, method: metodo, data: dati, dataType: 'xml' })
            .done(aggiornaPagina)
            .fail(function(xhr) {
                mostraErrore(xhr);
                mostraCarrello(carrello);
            });
    }

    // pulsante +
    $(document).on('click', '.btn-piu', function() {
        var id = $(this).closest('tr').data('id');
        var elemento = trovaElemento(id);
        modificaQuantita(elemento, elemento.quantita + 1);
    });

    // pulsante −
    $(document).on('click', '.btn-meno', function() {
        var id = $(this).closest('tr').data('id');
        var elemento = trovaElemento(id);
        if (elemento.quantita > 1) {
            modificaQuantita(elemento, elemento.quantita - 1);
        }
    });

    // prevede inserimento manuale della quantita sul campo numerico
    $(document).on('change', '.input-quantita', function() {
        var id = $(this).closest('tr').data('id');
        var elemento = trovaElemento(id);
        var nuovaQuantita = parseInt($(this).val(), 10);

        // prevede che se utente mette 0 allora evita "bug"
        if (isNaN(nuovaQuantita) || nuovaQuantita < 1) {
            $(this).val(elemento.quantita);
            return;
        }
        modificaQuantita(elemento, nuovaQuantita);
    });

    // gestione RIMUOVI
    $(document).on('click', '.btn-rimuovi', function() {
        var id = $(this).closest('tr').data('id');
        var elemento = trovaElemento(id);

        // Chiedo conferma: se l'utente preme Annulla, esco senza fare nulla
        var conferma = confirm('Vuoi davvero rimuovere "' + elemento.nome + '" dal carrello?');
        if (!conferma) {
            return;
        }

        inviaModifica('DELETE', elemento.id);
    });

    // button PROCEDI
    $('#buttonProcedi').on('click', function() {
        var pulsante = $(this).prop('disabled', true);
        $.ajax({ url: 'api/ordini', method: 'POST', dataType: 'xml' })
            .done(function(xml) {
                window.location.href = 'conferma.html?ordine=' + $(xml).find('ordine').attr('id');
            })
            .fail(function(xhr) {
                mostraErrore(xhr);
                pulsante.prop('disabled', false);
                // I prezzi potrebbero essere cambiati: ricarico il carrello
                $.get('api/carrello', aggiornaPagina, 'xml');
            });
    });

    // Cerca un elemento nell'array del carrello tramite id
    function trovaElemento(id) {
        return carrello.find(function(e) {
            return String(e.id) === String(id);
        });
    }

    // Aggiorna la quantità di un elemento nel database
    function modificaQuantita(elemento, nuovaQuantita) {
        inviaModifica('PUT', elemento.id, { quantita: nuovaQuantita });
    }

});

// Svuota il tbody e crea dinamicamente una riga per ogni elemento del carrello
function mostraCarrello(listaElementi) {

    $('#oggettiCarello').empty();

    if(listaElementi.length === 0)
    {
        // Carrello vuoto
        $('#oggettiCarello').html(`
            <tr id="carelloEmpty">
                <td colspan="6" style="text-align: center; padding: 20px; color: #7f8c8d;">
                    Il carrello è vuoto.
                    <a href="index.html">Torna allo shopping!</a>
                </td>
            </tr>
        `);
        return;
    }
    else{
        for(var i = 0; i < listaElementi.length; i++) {

            var elemento = listaElementi[i];

            // Totale parziale = prezzo unitario * quantita
            var totaleParziale = elemento.prezzo * elemento.quantita;

            var riga = `
                <tr data-id="${esc(elemento.id)}">

                    <td>
                        <img src="${esc(elemento.immagine)}"
                             alt="${esc(elemento.nome)}"
                             class="img-carrello">
                    </td>

                    <td>${esc(elemento.nome)}</td>

                    <td>€ ${elemento.prezzo.toFixed(2)}</td>

                    <td>
                        <button class="btn-meno">−</button>
                        <input type="number" class="input-quantita" min="1" max="99" value="${elemento.quantita}">
                        <button class="btn-piu">+</button>
                    </td>

                    <td class="totale-parziale">€ ${totaleParziale.toFixed(2)}</td>

                    <td>
                        <button class="btn-rimuovi">Rimuovi</button>
                    </td>

                </tr>
            `;

            $('#oggettiCarello').append(riga);

        }
    }
}

// Calcola il totale complessivo sommando i totali parziali.
function aggiornaTotali() {

    var totale = 0;

    $('#oggettiCarello tr[data-id]').each(function() {
        var testo = $(this).find('.totale-parziale').text();
        totale += parseFloat(testo.replace('€', '').trim());
    });

    $('#totaleEuro').text('€ ' + totale.toFixed(2));
}