$(document).ready(function() {

    var prodotti = null;
    aggiornaBadgeCarrello();
    $('#categoriaProdotto').on('change', function() {

        var categoria = $(this).val();

        if (!categoria) {

            $('#cercaProdotto').prop('disabled', true);
            $('#ordinaProdotto').prop('disabled', true);

            $('#grigliaProdotti').html(
                '<p id="messaggioIniziale">Seleziona una categoria per visualizzare i prodotti.</p>'
            );

            return;
        }

        if (categoria === 'all') {

            // TUTTE LE CATEGORIE
            $.when(
                $.ajax({ url: 'xml/elettronica.xml', dataType: 'xml' }),
                $.ajax({ url: 'xml/abbigliamento.xml', dataType: 'xml' }),
                $.ajax({ url: 'xml/libri.xml', dataType: 'xml' })
            ).done(function(elettronica, abbigliamento, libri) {

                var tutti = estraiProdotti(elettronica[0])
                    .concat(estraiProdotti(abbigliamento[0]))
                    .concat(estraiProdotti(libri[0]));

                caricaCatalogo(tutti);

            }).fail(function() {
                $('#grigliaProdotti').html('<p>Errore nel caricamento dei prodotti.</p>');
            });

        } else {

            // SINGOLA CATEGORIA: una richiesta AJAX sul suo file XML
            $.get('xml/' + categoria + '.xml', function(xml) {

                caricaCatalogo(estraiProdotti(xml));

            }, 'xml').fail(function() {
                $('#grigliaProdotti').html('<p>Errore nel caricamento dei prodotti.</p>');
            });
        }

    });

    // Salva i prodotti caricati, azzera ricerca e ordinamento e mostra il catalogo
    function caricaCatalogo(lista) {
        prodotti = lista;
        $('#cercaProdotto').val('').prop('disabled', false);
        $('#ordinaProdotto').val('').prop('disabled', false);
        aggiornaVista();
    }

    $('#cercaProdotto').on('input', aggiornaVista);
    $('#ordinaProdotto').on('change', aggiornaVista);


    function aggiornaVista() {
        if (prodotti === null) return;

        var testo = $('#cercaProdotto').val().toLowerCase().trim();
        var criterio = $('#ordinaProdotto').val();

        // filtro: nome, descrizione o marca
        var risultato = prodotti.filter(function(p) {
            return p.nome.toLowerCase().includes(testo) ||
                p.descrizione.toLowerCase().includes(testo) ||
                p.marca.toLowerCase().includes(testo);
        });

        risultato = ordinaProdotti(risultato, criterio);
        mostraProdotti(risultato);
    }


    $(document).on('click', '.btn-dettagli, .scheda-prodotto img, .scheda-prodotto h3', function() {

        var id = $(this).closest('.scheda-prodotto').data('id');
        var prodotto = trovaProdotto(id);

        if (prodotto) {
            apriModale(prodotto);
        }

    });

    // chiusura con il pulsante X
    $('#modale-chiudi').on('click', chiudiModale);

    // chiusura cliccando fuori dalla finestra
    $('#modaleDettaglioProdotto').on('click', function(e) {
        if (e.target === this) {
            chiudiModale();
        }
    });

    // chiusura con il tasto Esc
    $(document).on('keydown', function(e) {
        if (e.key === 'Escape') {
            chiudiModale();
        }
    });

    $(document).on('click', '.btn-carrello', function() {

        var id = $(this).closest('.scheda-prodotto').data('id');
        var prodotto = trovaProdotto(id);

        if (prodotto) {
            aggiungiAlCarrello(prodotto);
        }

    });


    function trovaProdotto(id) {
        return prodotti.find(function(p) {
            return String(p.id) === String(id);
        });
    }

});


function mostraProdotti(listaProdotti) {

    $('#grigliaProdotti').empty();

    if(listaProdotti.length === 0)
    {
        $('#grigliaProdotti').html('<p>Nessun prodotto trovato!</p>');
        return;
    }
    else{
        for(var i = 0; i < listaProdotti.length; i++) {

            var prodotto = listaProdotti[i];
            var classeDisp = prodotto.disponibilita === 'Disponibile' ? 'disponibile' : 'non-disponibile';
            var scheda = ` 
                <div class="scheda-prodotto" data-id="${prodotto.id}">
            
                    <img src="${prodotto.immagine}"
                         alt="${prodotto.nome}">
            
                    <div class="scheda-info">
            
                        <h3>${prodotto.nome}</h3>
            
                        <p class="marca">${prodotto.marca}</p>
            
                        <p class="descrizione">${prodotto.descrizione}</p>
            
                        <p class="prezzo">
                            € ${prodotto.prezzo.toFixed(2)}
                        </p>
            
                        <p class="${classeDisp}">${prodotto.disponibilita}</p>
            
                        <button class="btn-dettagli">Visualizza dettagli</button>
                        <button class="btn-carrello">Aggiungi al carrello</button>
            
                    </div>
            
                </div>
            `;

            $('#grigliaProdotti').append(scheda);

        }
    }

}


function ordinaProdotti(lista, criterio) {
    var copia = lista.slice();

    switch (criterio) {
        case 'prezzoCrescente':
            copia.sort(function(a, b) { return a.prezzo - b.prezzo; });
            break;
        case 'prezzoDecrescente':
            copia.sort(function(a, b) { return b.prezzo - a.prezzo; });
            break;
        case 'nomeCrescente':
            copia.sort(function(a, b) { return a.nome.localeCompare(b.nome); });
            break;
        case 'nomeDecrescente':
            copia.sort(function(a, b) { return b.nome.localeCompare(a.nome); });
            break;
    }
    return copia;
}

// Popola la modale con i dati del prodotto e la mostra
function apriModale(prodotto) {
    $('#modale-immagine').attr('src', prodotto.immagine).attr('alt', prodotto.nome);
    $('#modale-nome').text(prodotto.nome);
    $('#modale-marca').text(prodotto.marca);
    $('#modale-prezzo').text('€ ' + prodotto.prezzo.toFixed(2));
    $('#modale-disponibilita').text(prodotto.disponibilita);
    $('#modale-descrizione').text(prodotto.descrizione);

    $('#modaleDettaglioProdotto').addClass('attivo');   // il CSS la rende visibile (display: flex)
}

function chiudiModale() {
    $('#modaleDettaglioProdotto').removeClass('attivo');
}

// pop che simula ajax
function aggiungiAlCarrello(prodotto) {
    alert('Prodotto aggiunto al carrello: ' + prodotto.nome + ' (id: ' + prodotto.id + ')');
}

// Legge carrello.xml
function aggiornaBadgeCarrello() {

    $.get('xml/carrello.xml', function(xml) {

        var totaleArticoli = 0;

        $(xml).find('elemento').each(function() {
            totaleArticoli += parseInt($(this).find('quantita').text(), 10);
        });

        $('#countArticoli').text(totaleArticoli);

    }).fail(function() {
        $('#countArticoli').text('0');
    });
}

// Legge un documento XML e restituisce l'array di oggetti prodotto
function estraiProdotti(xml) {

    var lista = [];

    $(xml).find('prodotto').each(function() {

        var nuovoProdotto = {
            id: $(this).find('id').text(),
            nome: $(this).find('nome').text(),
            descrizione: $(this).find('descrizione').text(),
            prezzo: parseFloat($(this).find('prezzo').text()),
            marca: $(this).find('marca').text(),
            immagine: $(this).find('immagine').text(),
            disponibilita: $(this).find('disponibilita').text()
        };

        lista.push(nuovoProdotto);

    });

    return lista;
}