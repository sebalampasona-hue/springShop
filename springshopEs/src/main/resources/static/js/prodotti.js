$(document).ready(function() {

    // Prodotti caricati dall'archivio. null = nessuna categoria ancora caricata
    var prodotti = null;

    /* la chiamata a caricaBadge() presente in comune.js permette al caricamento della pagina index di
    sostituire il numerino di default 0 del carrello e aggiornalo*/
    caricaBadge();

    /* carica le categorie presenti a db sulla tabella categorie. Soluzione scalabile, mentre prima erano fisse su index.html */
    caricaCategorie();

    // Scelta di una categoria: chiede i prodotti all'archivio
    $('#categoriaProdotto').on('change', function() {

        var categoria = $(this).val();
        $('#mostraTutti').prop('hidden', true);

        // Nessuna categoria scelta: disattiva ricerca e ordinamento e torna al messaggio iniziale
        if (!categoria) {

            $('#cercaProdotto').prop('disabled', true);
            $('#ordinaProdotto').prop('disabled', true);

            $('#grigliaProdotti').html(
                '<p id="messaggioIniziale">Seleziona una categoria per visualizzare i prodotti.</p>'
            );

            return;
        }

        // L'archivio restituisce un insieme casuale di prodotti ("all" = tutte le categorie)
        $.get(ARCHIVIO_URL + '/prodotti', { categoria: categoria, limite: categoria === 'all' ? 10 : 4 }, function(xml) {

            // Ignora la risposta se nel frattempo e' stata scelta un'altra categoria
            if ($('#categoriaProdotto').val() === categoria) {
                caricaCatalogo(estraiProdotti(xml));
            }

        }, 'xml').fail(function(xhr) {
            if ($('#categoriaProdotto').val() !== categoria) return;
            prodotti = null;
            $('#cercaProdotto, #ordinaProdotto').prop('disabled', true);
            $('#grigliaProdotti').html('<p class="errore-catalogo">Impossibile caricare i prodotti. ' + esc(testoErrore(xhr)) + '</p>');
        });

    });

    /* carica le categorie presenti a db sulla tabella categorie. Soluzione scalabile, mentre prima erano fisse su index.html */
    function caricaCategorie() {
        $.get(ARCHIVIO_URL + '/categorie', function(xml) {
            $(xml).find('categoria').each(function() {
                $('<option>')
                    .val($(this).find('codice').text())
                    .text($(this).find('nome').text())
                    .appendTo('#categoriaProdotto');
            });
        }, 'xml').fail(function(xhr) {
            $('#grigliaProdotti').html('<p class="errore-catalogo">Impossibile caricare le categorie. ' + esc(testoErrore(xhr)) + '</p>');
        });
    }

    // Salva i prodotti caricati, azzera ricerca e ordinamento e mostra il catalogo
    function caricaCatalogo(lista) {
        prodotti = lista;
        $('#cercaProdotto').val('').prop('disabled', false);
        $('#ordinaProdotto').val('').prop('disabled', false);
        $('#mostraTutti').prop('hidden', false);
        aggiornaVista();
    }

    $('#mostraTutti').on('click', mostraTutti);

    /* Aggiunge ai prodotti gia' visibili quelli che mancano. Limite a 100 valido attualemente.
    Se la categoria supera 100 prodotti, il button comunque non li mostrebberebbe. Valido attualmente, sostituibile con paginazione*/
    function mostraTutti() {
        var pulsante = $('#mostraTutti').prop('disabled', true);
        var categoria = $('#categoriaProdotto').val();
        var iniziali = prodotti;

        $.get(ARCHIVIO_URL + '/prodotti', { categoria: categoria, limite: 100 }, function(xml) {

            // Ignora la risposta se nel frattempo e' cambiata la categoria
            if ($('#categoriaProdotto').val() !== categoria || prodotti !== iniziali) return;

            // filter tiene solo i prodotti non ancora in lista (niente doppioni), concat li aggiunge in fondo
            var mancanti = estraiProdotti(xml).filter(function(p) { return !trovaProdotto(p.id); });
            prodotti = prodotti.concat(mancanti);
            pulsante.prop('hidden', true);
            aggiornaVista();      // ricerca e ordinamento scelti restano attivi

        }, 'xml').fail(mostraErrore).always(function() { pulsante.prop('disabled', false); });
    }

    // 'input' scatta a ogni lettera digitata, 'change' quando si sceglie una voce del menu
    $('#cercaProdotto').on('input', aggiornaVista);
    $('#ordinaProdotto').on('change', aggiornaVista);


    /* Filtra, ordina e mostra i prodotti gia' caricati, senza una nuova richiesta al server.
    La lista prodotti non viene modificata: filter ne crea una nuova */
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


    /* Apre i dettagli cliccando su pulsante, immagine o nome.
    Delega degli eventi: le schede non esistono ancora all'apertura della pagina, quindi il clic si collega a document */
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
        // solo se il clic e' sullo sfondo e non dentro la finestra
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

    // Aggiunge al carrello: anche qui delega degli eventi. aggiungiAlCarrello e' in comune.js
    $(document).on('click', '.btn-carrello', function() {

        var id = $(this).closest('.scheda-prodotto').data('id');
        var prodotto = trovaProdotto(id);

        if (prodotto) {
            aggiungiAlCarrello(prodotto.id, prodotto.nome, $(this));
        }

    });


    // Cerca un prodotto per id nella lista gia' caricata (undefined se non c'e')
    function trovaProdotto(id) {
        return prodotti.find(function(p) {
            return String(p.id) === String(id);
        });
    }

});


// Crea una scheda per ogni prodotto della lista e la inserisce nella griglia
function mostraProdotti(listaProdotti) {

    // Toglie le schede precedenti, altrimenti le nuove si aggiungerebbero sotto
    $('#grigliaProdotti').empty();

    if(listaProdotti.length === 0)
    {
        $('#grigliaProdotti').html('<p>Nessun prodotto trovato!</p>');
        return;
    }
    else{
        for(var i = 0; i < listaProdotti.length; i++) {

            var prodotto = listaProdotti[i];
            // Classe CSS della disponibilita'; se non disponibile il pulsante del carrello e' disattivato
            var classeDisp = prodotto.disponibilita === 'Disponibile' ? 'disponibile' : 'non-disponibile';
            // data-id serve ai clic per sapere di quale prodotto si tratta; esc() evita che i dati siano eseguiti come HTML
            var scheda = ` 
                <div class="scheda-prodotto" data-id="${esc(prodotto.id)}">
            
                    <img src="${esc(prodotto.immagine)}"
                         alt="${esc(prodotto.nome)}">
            
                    <div class="scheda-info">
            
                        <h3>${esc(prodotto.nome)}</h3>
            
                        <p class="marca">${esc(prodotto.marca)}</p>
            
                        <p class="descrizione">${esc(prodotto.descrizione)}</p>
            
                        <p class="prezzo">
                            € ${prodotto.prezzo.toFixed(2)}
                        </p>
            
                        <p class="${classeDisp}">${esc(prodotto.disponibilita)}</p>
            
                        <button class="btn-dettagli">Visualizza dettagli</button>
                        <button class="btn-carrello" ${classeDisp === 'disponibile' ? '' : 'disabled'}>Aggiungi al carrello</button>
            
                    </div>
            
                </div>
            `;

            $('#grigliaProdotti').append(scheda);

        }
    }

}


// Restituisce la lista ordinata secondo la voce scelta nel menu
function ordinaProdotti(lista, criterio) {
    // sort modifica la lista su cui lavora: ordino una copia
    var copia = lista.slice();

    /*
    SORT
    Confronta i prodotti a due a due, a e b, e guarda il numero restituito:
    - negativo: a va prima
    - positivo: b va prima
    - zero: restano nell'ordine in cui erano

    LOCALCOMPARE
    Confronta due testi in ordine alfabetico e restituisce anche lui un numero negativo, positivo o zero.
     */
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

// Toglie la classe: la modale torna nascosta
function chiudiModale() {
    $('#modaleDettaglioProdotto').removeClass('attivo');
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