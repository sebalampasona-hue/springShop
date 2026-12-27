$(document).ready(function() {

    var carrello = [];

    $.get('xml/carrello.xml', function(xml) {

        $(xml).find('elemento').each(function() {

            //Leggo ogni campo
            var idProdotto = $(this).find('idProdotto').text();
            var nomeProdotto = $(this).find('nome').text();
            var prezzoUnitario = parseFloat($(this).find('prezzoUnitario').text());
            var quantitaProdotto = parseInt($(this).find('quantita').text(), 10);
            var immagineProdotto = $(this).find('immagine').text();

            // Creo l'oggetto in cui inserisco tutti i dati
            var nuovoElemento = {
                id: idProdotto,
                nome: nomeProdotto,
                prezzo: prezzoUnitario,
                quantita: quantitaProdotto,
                immagine: immagineProdotto
            };

            carrello.push(nuovoElemento);

        });

        mostraCarrello(carrello);
        aggiornaTotali();

    }).fail(function() {
        $('#oggettiCarello').html(
            '<tr><td colspan="6" style="text-align:center;">Errore nel caricamento del carrello.</td></tr>'
        );
    });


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

        // Simula backend ajax
        alert('Rimozione del prodotto: ' + elemento.nome + ' (id: ' + elemento.id + ')');

        // Rimozione solo lato client utile a ricalcolo del prezzo
        carrello = carrello.filter(function(e) {
            return String(e.id) !== String(id);
        });

        mostraCarrello(carrello);
        aggiornaTotali();
    });

    // button PROCEDI
    $('#buttonProcedi').on('click', function() {
        alert('Predispozione ad ajax verso backend.');
    });

    // Cerca un elemento nell'array del carrello tramite id
    function trovaElemento(id) {
        return carrello.find(function(e) {
            return String(e.id) === String(id);
        });
    }

    // Aggiorna la quantità di un elemento (alert + ricalcolo lato client)
    function modificaQuantita(elemento, nuovaQuantita) {

        // Simulazione backend, previsto ajax
        alert('Quantità di "' + elemento.nome + '" (id: ' + elemento.id + ') aggiornata a ' + nuovaQuantita);

        elemento.quantita = nuovaQuantita;
        mostraCarrello(carrello);
        aggiornaTotali();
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
                <tr data-id="${elemento.id}">

                    <td>
                        <img src="${elemento.immagine}"
                             alt="${elemento.nome}"
                             class="img-carrello">
                    </td>

                    <td>${elemento.nome}</td>

                    <td>€ ${elemento.prezzo.toFixed(2)}</td>

                    <td>
                        <button class="btn-meno">−</button>
                        <input type="number" class="input-quantita" min="1" value="${elemento.quantita}">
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