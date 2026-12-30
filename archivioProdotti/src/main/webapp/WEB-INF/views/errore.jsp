<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Pagina mostrata per gli errori 404 e 500, come indicato in web.xml --%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Errore</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css?v=4">
</head>
<body>
<main class="riquadro stretto">
    <h1>${pageContext.response.status == 404 ? 'Pagina non trovata' : 'Si è verificato un errore'}</h1>
    <p>${pageContext.response.status == 404 ? 'L\'indirizzo richiesto non esiste.' : 'Operazione non riuscita. Controlla che il database sia attivo e riprova.'}</p>
    <p><a href="${pageContext.request.contextPath}/admin/prodotti">Torna all'archivio</a></p>
</main>
</body>
</html>
