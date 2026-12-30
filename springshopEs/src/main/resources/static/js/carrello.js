/*
 carrello.js: fa funzionare carrello.html.
 Giro di ogni operazione: clic -> richiesta al backend -> il database viene aggiornato ->
 il backend risponde con il carrello aggiornato in XML -> aggiornaPagina ridisegna tutto.
*/
$(document).ready(function() {

    // Prodotti nel carrello, letti dall'ultima risposta del backend
    var carrello = [];

    /* All'apertura della pagina chiede il carrello a Spring Boot (GET api/carrello).
    Se va male scrive l'errore nella tabella e disattiva "Procedi all'ordine" */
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
    /* metodo: PUT cambia la quantita', DELETE rimuove. id: il prodotto. dati: la nuova quantita' (solo per PUT).
    Esempio: PUT api/carrello/elementi/101 con quantita=3 */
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
    /* Le righe della tabella sono create da mostraCarrello, quindi i clic usano la delega su document.
    closest('tr').data('id') risale alla riga cliccata e ne legge l'id del prodotto */
    $(document).on('click', '.btn-piu', function() {
        var id = $(this).closest('tr').data('id');
        var elemento = trovaElemento(id);
        modificaQuantita(elemento, elemento.quantita + 1);
    });

    // pulsante −
    $(document).on('click', '.btn-meno', function() {
        var id = $(this).closest('tr').data('id');
        var elemento = trovaElemento(id);
        // Sotto 1 non si scende: per togliere il prodotto c'e' Rimuovi
        if (elemento.quantita > 1) {
            modificaQuantita(elemento, elemento.quantita - 1);
        }
    });

    // prevede inserimento manuale della quantita sul campo numerico
    $(document).on('change', '.input-quantita', function() {
        var id = $(this).closest('tr').data('id');
        var elemento = trovaElemento(id);
        // Il valore del campo e' un testo: parseInt lo trasforma in numero intero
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

        // Conferma data: chiede al backend di cancellare il prodotto dal carrello
        inviaModifica('DELETE', elemento.id);
    });

    // button PROCEDI
    /* Checkout: POST api/ordini crea l'ordine nel database e svuota il carrello.
    Il backend risponde con l'ordine creato: il suo id finisce nell'indirizzo di conferma.html */
    $('#buttonProcedi').on('click', function() {
        // Disattivato durante la richiesta, per non inviare due ordini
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
    // String() perche' data('id') restituisce un numero, mentre l'id letto dall'XML e' un testo
    function trovaElemento(id) {
        return carrello.find(function(e) {
            return String(e.id) === String(id);
        });
    }

    // Aggiorna la quantità di un elemento nel database
    // La usano +, - e il campo numerico. Il controllo tra 1 e 99 lo fa il backend
    function modificaQuantita(elemento, nuovaQuantita) {
        inviaModifica('PUT', elemento.id, { quantita: nuovaQuantita });
    }

});

// Svuota il tbody e crea dinamicamente una riga per ogni elemento del carrello
function mostraCarrello(listaElementi) {

    // Toglie le righe precedenti, altrimenti le nuove si aggiungerebbero sotto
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

            // data-id serve ai pulsanti per sapere di quale prodotto si tratta; esc() evita che i dati siano eseguiti come HTML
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
// Legge i totali parziali dalle righe della tabella. E' solo per la vista: il totale dell'ordine lo calcola il backend
function aggiornaTotali() {

    var totale = 0;

    $('#oggettiCarello tr[data-id]').each(function() {
        var testo = $(this).find('.totale-parziale').text();
        // "€ 25.00" -> toglie il simbolo e gli spazi -> 25
        totale += parseFloat(testo.replace('€', '').trim());
    });

    $('#totaleEuro').text('€ ' + totale.toFixed(2));
}