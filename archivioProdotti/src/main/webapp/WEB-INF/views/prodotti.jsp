<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- ctx = percorso dell'applicazione (/archivioProdotti), da mettere davanti ai link --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- View dell'elenco. prodotti e messaggio li prepara AdminProdottiServlet --%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Archivio Prodotti</title>
    <link rel="stylesheet" href="${ctx}/css/admin.css?v=4">
</head>
<body>
<header>
    <h1>Archivio Prodotti</h1>
    <form method="post" action="${ctx}/logout"><button type="submit">Esci</button></form>
</header>
<%-- Due colonne: filtri a sinistra, elenco a destra --%>
<div class="pagina">
<aside class="riquadro">
    <h2>Filtri</h2>
    <%-- Filtri. GET e non POST: e' una ricerca, non modifica nulla. ${param.x} rilegge il valore gia' scelto --%>
    <form class="filtri" method="get" action="${ctx}/admin/prodotti">
        <div>
            <label for="testo">Cerca</label>
            <input id="testo" name="testo" type="search" placeholder="Nome, marca o descrizione" value="<c:out value='${param.testo}'/>">
        </div>
        <div>
            <label for="categoria">Categoria</label>
            <select id="categoria" name="categoria">
                <option value="">Tutte</option>
                <c:forEach var="c" items="${categorie}">
                    <option value="${c.id}" ${param.categoria eq c.id.toString() ? 'selected' : ''}><c:out value="${c.nome}"/></option>
                </c:forEach>
            </select>
        </div>
        <div>
            <label for="disponibile">Disponibilità</label>
            <select id="disponibile" name="disponibile">
                <option value="">Tutti</option>
                <option value="si" ${param.disponibile eq 'si' ? 'selected' : ''}>Disponibili</option>
                <option value="no" ${param.disponibile eq 'no' ? 'selected' : ''}>Non disponibili</option>
            </select>
        </div>
        <div>
            <label for="ordine">Ordina per</label>
            <select id="ordine" name="ordine">
                <option value="">Categoria</option>
                <option value="nome" ${param.ordine eq 'nome' ? 'selected' : ''}>Nome</option>
                <option value="prezzoCrescente" ${param.ordine eq 'prezzoCrescente' ? 'selected' : ''}>Prezzo crescente</option>
                <option value="prezzoDecrescente" ${param.ordine eq 'prezzoDecrescente' ? 'selected' : ''}>Prezzo decrescente</option>
                <option value="recenti" ${param.ordine eq 'recenti' ? 'selected' : ''}>Ultime modifiche</option>
            </select>
        </div>
        <div class="filtri-azioni">
            <button type="submit">Filtra</button>
            <a class="pulsante secondario" href="${ctx}/admin/prodotti">Azzera</a>
        </div>
    </form>
</aside>
<main class="riquadro">
    <c:if test="${not empty messaggio}"><p class="messaggio"><c:out value="${messaggio}"/></p></c:if>
    <div class="testata">
        <div>
            <h2>Prodotti</h2>
            <p>${prodotti.size()} ${prodotti.size() == 1 ? 'prodotto trovato' : 'prodotti trovati'}</p>
        </div>
        <a class="pulsante" href="${ctx}/admin/prodotti/nuovo">+ Nuovo prodotto</a>
    </div>

    <div class="tabella">
    <table>
        <thead>
        <tr><th>Id</th><th>Immagine</th><th>Nome</th><th>Marca</th><th>Categoria</th><th class="prezzo">Prezzo</th><th>Disponibilità</th><th class="azioni">Azioni</th></tr>
        </thead>
        <tbody>
        <%-- Una riga per prodotto. c:out scrive il testo rendendo innocuo l'HTML (protezione da XSS) --%>
        <c:forEach var="p" items="${prodotti}">
            <tr>
                <td>${p.id}</td>
                <%-- Le immagini caricate stanno in questa applicazione, le originali nel front-end --%>
                <td><img class="miniatura" width="44" height="44" alt="" loading="lazy" src="<c:out value="${p.immagine.startsWith('api/immagini/') ? ctx : frontend}/${p.immagine}"/>"></td>
                <td class="nome"><c:out value="${p.nome}"/></td>
                <td><c:out value="${p.marca}"/></td>
                <td><c:out value="${p.categoria.nome}"/></td>
                <td class="prezzo">€ ${p.prezzo}</td>
                <td><span class="stato ${p.disponibile ? 'si' : ''}">${p.disponibile ? 'Disponibile' : 'Non disponibile'}</span></td>
                <td class="azioni">
                    <a class="pulsante secondario" href="${ctx}/admin/prodotti/modifica?id=${p.id}">Modifica</a>
                    <%-- Eliminazione con POST e conferma: un semplice link (GET) non deve modificare dati --%>
                    <form method="post" action="${ctx}/admin/prodotti/elimina"
                          onsubmit="return confirm('Eliminare definitivamente questo prodotto?');">
                        <input type="hidden" name="id" value="${p.id}">
                        <button type="submit" class="pericolo">Elimina</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty prodotti}"><tr><td colspan="8" class="vuoto">Nessun prodotto trovato.</td></tr></c:if>
        </tbody>
    </table>
    </div>
</main>
</div>
</body>
</html>
