/*
 conferma.js: riempie conferma.html dopo il checkout.
 carrello.js crea l'ordine e apre conferma.html?ordine=12; qui si legge il 12 e si chiede l'ordine al backend.
*/
$(document).ready(function() {

    // L'id arriva dall'indirizzo: conferma.html?ordine=12
    var id = new URLSearchParams(window.location.search).get('ordine');

    /* GET api/ordini/12. Se l'id manca usa 0, che non esiste: il backend risponde con un errore.
    encodeURIComponent rende innocui eventuali caratteri speciali scritti nell'indirizzo */
    $.get('api/ordini/' + encodeURIComponent(id || 0), function(xml) {
        // Risposta arrivata: id e totale sono attributi del tag <ordine>
        var ordine = $(xml).find('ordine');
        $('#titoloConferma').text('Grazie, il tuo ordine è stato effettuato!');
        $('#testoConferma').text('Ordine n. ' + ordine.attr('id') + ', totale ' + euro(parseFloat(ordine.attr('totale'))) + '.');
    }, 'xml').fail(function(xhr) {
        // Ordine non trovato o servizio non raggiungibile
        $('#titoloConferma').text('Impossibile mostrare l\'ordine');
        $('#testoConferma').text(testoErrore(xhr));
    });

});
