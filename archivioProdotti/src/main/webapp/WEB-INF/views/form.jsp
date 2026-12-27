<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="titolo" value="${empty prodotto.id ? 'Nuovo prodotto' : 'Modifica prodotto'}"/>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${titolo}</title>
    <link rel="stylesheet" href="${ctx}/css/admin.css">
</head>
<body>
<main class="riquadro stretto">
    <h1>${titolo}</h1>
    <c:forEach var="e" items="${errori}"><p class="errore"><c:out value="${e}"/></p></c:forEach>
    <form method="post" action="${ctx}/admin/prodotti/salva">
        <input type="hidden" name="id" value="${prodotto.id}">

        <label for="nome">Nome</label>
        <input id="nome" name="nome" maxlength="150" required value="<c:out value='${prodotto.nome}'/>">

        <label for="marca">Marca</label>
        <input id="marca" name="marca" maxlength="100" required value="<c:out value='${prodotto.marca}'/>">

        <label for="categoria">Categoria</label>
        <select id="categoria" name="categoria" required>
            <option value="">--- Scegli ---</option>
            <c:forEach var="c" items="${categorie}">
                <option value="${c.id}" ${c.id == prodotto.categoria.id ? 'selected' : ''}><c:out value="${c.nome}"/></option>
            </c:forEach>
        </select>

        <label for="prezzo">Prezzo (€)</label>
        <input id="prezzo" name="prezzo" type="number" min="0.01" step="0.01" required value="${prodotto.prezzo}">

        <label for="descrizione">Descrizione</label>
        <textarea id="descrizione" name="descrizione" rows="4" maxlength="1000" required><c:out value="${prodotto.descrizione}"/></textarea>

        <label for="immagine">Immagine (percorso nel front-end, es. images/tablet.jpg)</label>
        <input id="immagine" name="immagine" maxlength="255" required value="<c:out value='${prodotto.immagine}'/>">

        <label class="spunta">
            <input type="checkbox" name="disponibile" ${prodotto.disponibile ? 'checked' : ''}> Disponibile
        </label>

        <button type="submit">Salva</button>
        <a href="${ctx}/admin/prodotti">Annulla</a>
    </form>
</main>
</body>
</html>
