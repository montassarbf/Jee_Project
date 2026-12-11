<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% boolean agirLignes = false; %>
<h1 class="page-title">Travail <%= ((travail.getReference()) == null ? "" : String.valueOf((travail.getReference())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></h1>
<p class="page-sub"><a class="ref" href="<%= chemin %>/travaux">← Retour à mes travaux</a></p>

<%@ include file="/WEB-INF/jsp/_travail_info.jsp" %>
<%@ include file="/WEB-INF/jsp/_travail_lignes.jsp" %>
<%@ include file="/WEB-INF/jsp/_travail_paiements.jsp" %>

<% if (travail.getStatut() == StatutTravail.EN_ATTENTE && travail.getMontantPaye() == 0) { %>
<form method="post" action="<%= chemin %>" style="margin-top:22px" onsubmit="return confirm('Annuler ce travail ?');">
    <input type="hidden" name="action" value="annulerTravail">
    <input type="hidden" name="travailId" value="<%= travail.getId() %>">
    <button type="submit" class="btn-sm danger">Annuler ce travail</button>
</form>
<% } %>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
