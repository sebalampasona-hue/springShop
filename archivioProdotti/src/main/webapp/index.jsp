<%-- Pagina iniziale: manda all'elenco dei prodotti. Se non si e' collegati, AdminFilter porta al login --%>
<% response.sendRedirect(request.getContextPath() + "/admin/prodotti"); %>
