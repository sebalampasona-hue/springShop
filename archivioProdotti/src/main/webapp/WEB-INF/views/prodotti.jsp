<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Archivio Prodotti</title>
    <link rel="stylesheet" href="${ctx}/css/admin.css">
</head>
<body>
<header>
    <h1>Archivio Prodotti</h1>
    <form method="post" action="${ctx}/logout"><button type="submit">Esci</button></form>
</header>
<main class="riquadro">
    <c:if test="${not empty messaggio}"><p class="messaggio"><c:out value="${messaggio}"/></p></c:if>
    <p><a class="pulsante" href="${ctx}/admin/prodotti/nuovo">+ Nuovo prodotto</a></p>
    <table>
        <thead>
        <tr><th>Id</th><th>Nome</th><th>Marca</th><th>Categoria</th><th>Prezzo</th><th>Disponibile</th><th>Azioni</th></tr>
        </thead>
        <tbody>
        <c:forEach var="p" items="${prodotti}">
            <tr>
                <td>${p.id}</td>
                <td><c:out value="${p.nome}"/></td>
                <td><c:out value="${p.marca}"/></td>
                <td><c:out value="${p.categoria.nome}"/></td>
                <td>€ ${p.prezzo}</td>
                <td>${p.disponibile ? 'Sì' : 'No'}</td>
                <td class="azioni">
                    <a class="pulsante" href="${ctx}/admin/prodotti/modifica?id=${p.id}">Modifica</a>
                    <form method="post" action="${ctx}/admin/prodotti/elimina"
                          onsubmit="return confirm('Eliminare definitivamente questo prodotto?');">
                        <input type="hidden" name="id" value="${p.id}">
                        <button type="submit" class="pericolo">Elimina</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty prodotti}"><tr><td colspan="7">Nessun prodotto in archivio.</td></tr></c:if>
        </tbody>
    </table>
</main>
</body>
</html>
