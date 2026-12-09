<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% boolean agirLignes = false; %>
<h1 class="page-title">Travail <%= Util.esc(travail.getReference()) %></h1>
<p class="page-sub"><a class="ref" href="<%= chemin %>?page=travaux">← Retour aux travaux</a></p>

<% if (!travail.estValide() && travail.getStatut() != StatutTravail.ANNULE) { %>
<form method="post" action="<%= chemin %>" style="margin-bottom:18px">
    <input type="hidden" name="action" value="validerTravail">
    <input type="hidden" name="travailId" value="<%= travail.getId() %>">
    <input type="hidden" name="retour" value="detail&id=<%= travail.getId() %>">
    <button type="submit" class="btn-primary">Valider ce travail</button>
</form>
<% } %>

<%@ include file="/WEB-INF/jsp/_travail_info.jsp" %>
<%@ include file="/WEB-INF/jsp/_travail_lignes.jsp" %>
<%@ include file="/WEB-INF/jsp/_travail_paiements.jsp" %>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
