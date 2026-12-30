<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- View del login. Le JSP in WEB-INF non si aprono dal browser: ci si arriva solo da una servlet --%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Archivio Prodotti - Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css?v=4">
</head>
<body>
<main class="riquadro stretto">
    <h1>Area amministrazione</h1>
    <%-- errore lo imposta LoginServlet quando le credenziali sono sbagliate --%>
    <c:if test="${not empty errore}"><p class="errore"><c:out value="${errore}"/></p></c:if>
    <%-- POST: la password viaggia nel corpo della richiesta e non nell'indirizzo --%>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <label for="user">Utente</label>
        <input id="user" name="user" required autofocus autocomplete="username">
        <label for="password">Password</label>
        <input id="password" name="password" type="password" required autocomplete="current-password">
        <button type="submit">Accedi</button>
    </form>
</main>
</body>
</html>
