$(document).ready(function() {

    // L'id arriva dall'indirizzo: conferma.html?ordine=12
    var id = new URLSearchParams(window.location.search).get('ordine');

    $.get('api/ordini/' + encodeURIComponent(id || 0), function(xml) {
        var ordine = $(xml).find('ordine');
        $('#titoloConferma').text('Grazie, il tuo ordine è stato effettuato!');
        $('#testoConferma').text('Ordine n. ' + ordine.attr('id') + ', totale ' + euro(parseFloat(ordine.attr('totale'))) + '.');
    }, 'xml').fail(function(xhr) {
        $('#titoloConferma').text('Impossibile mostrare l\'ordine');
        $('#testoConferma').text(testoErrore(xhr));
    });

});
