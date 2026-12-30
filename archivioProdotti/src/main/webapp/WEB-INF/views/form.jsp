<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- Lo stesso form serve per inserire (id vuoto) e per modificare --%>
<c:set var="titolo" value="${empty prodotto.id ? 'Nuovo prodotto' : 'Modifica prodotto'}"/>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${titolo}</title>
    <link rel="stylesheet" href="${ctx}/css/admin.css?v=4">
</head>
<body>
<header>
    <h1>Archivio Prodotti</h1>
    <form method="post" action="${ctx}/logout"><button type="submit">Esci</button></form>
</header>
<main class="riquadro scheda">
    <p class="indietro"><a href="${ctx}/admin/prodotti">← Torna ai prodotti</a></p>
    <h2>${titolo}</h2>
    <%-- Errori trovati da ProdottoService.valida() --%>
    <c:forEach var="e" items="${errori}"><p class="errore"><c:out value="${e}"/></p></c:forEach>

    <%-- multipart/form-data: necessario per inviare un file insieme ai campi --%>
    <form class="scheda-form" method="post" action="${ctx}/admin/prodotti/salva" enctype="multipart/form-data">
        <%-- Campo nascosto: vuoto = prodotto nuovo, altrimenti dice quale prodotto aggiornare --%>
        <input type="hidden" name="id" value="${prodotto.id}">
        <%-- Conserva l'immagine attuale: se non si sceglie un file resta quella --%>
        <input type="hidden" name="immagine" value="<c:out value='${prodotto.immagine}'/>">

        <%-- Colonna sinistra: immagine --%>
        <div>
            <div class="foto">
                <img id="anteprima" class="anteprima" alt="Immagine del prodotto" src="<c:out value='${anteprima}'/>" ${empty anteprima ? 'hidden' : ''}>
                <span class="senza-foto">Nessuna immagine</span>
            </div>
            <label for="file">${empty prodotto.immagine ? 'Scegli immagine' : 'Cambia immagine'}</label>
            <input id="file" name="file" type="file" aria-describedby="aiutoFile" accept="image/jpeg,image/png,image/gif,image/webp" ${empty prodotto.immagine ? 'required' : ''}>
            <p id="aiutoFile" class="aiuto">JPEG, PNG, GIF o WebP, massimo 5 MB</p>
        </div>

        <%-- Colonna destra: dati. required e maxlength aiutano l'utente, ma il controllo che conta e' quello sul server --%>
        <div class="campi">
            <div class="intero">
                <label for="nome">Nome</label>
                <input id="nome" name="nome" maxlength="150" required value="<c:out value='${prodotto.nome}'/>">
            </div>
            <div>
                <label for="marca">Marca</label>
                <input id="marca" name="marca" maxlength="100" required value="<c:out value='${prodotto.marca}'/>">
            </div>
            <div>
                <label for="categoria">Categoria</label>
                <select id="categoria" name="categoria" required>
                    <option value="">--- Scegli ---</option>
                    <%-- Categorie dal database; resta selezionata quella del prodotto --%>
                    <c:forEach var="c" items="${categorie}">
                        <option value="${c.id}" ${c.id == prodotto.categoria.id ? 'selected' : ''}><c:out value="${c.nome}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label for="prezzo">Prezzo (€)</label>
                <input id="prezzo" name="prezzo" type="number" min="0.01" step="0.01" required value="${prodotto.prezzo}">
            </div>
            <div>
                <label class="spunta riga-spunta">
                    <input type="checkbox" name="disponibile" ${prodotto.disponibile ? 'checked' : ''}> Disponibile
                </label>
            </div>
            <div class="intero">
                <label for="descrizione">Descrizione</label>
                <textarea id="descrizione" name="descrizione" rows="5" maxlength="1000" required><c:out value="${prodotto.descrizione}"/></textarea>
            </div>
        </div>

        <div class="scheda-azioni">
            <a class="pulsante secondario" href="${ctx}/admin/prodotti">Annulla</a>
            <button type="submit">Salva prodotto</button>
        </div>
    </form>
</main>
<%-- Appena si sceglie un file: controlla la dimensione e ne mostra l'anteprima, prima dell'invio --%>
<script>
    document.getElementById("file").addEventListener("change", function () {
        var file = this.files[0];
        var troppoGrande = file && file.size > ${immagineMassima};
        this.setCustomValidity(troppoGrande ? "L'immagine supera i 5 MB." : "");
        this.reportValidity();
        if (file && !troppoGrande) {
            var anteprima = document.getElementById("anteprima");
            anteprima.src = URL.createObjectURL(file);
            anteprima.hidden = false;
        }
    });
</script>
</body>
</html>
