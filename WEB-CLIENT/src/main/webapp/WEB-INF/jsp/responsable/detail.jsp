<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% boolean agirLignes = false; %>
<h1 class="page-title">Travail <%= ((travail.getReference()) == null ? "" : String.valueOf((travail.getReference())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></h1>
<p class="page-sub"><a class="ref" href="<%= chemin %>/travaux">← Retour aux travaux</a></p>

<%@ include file="/WEB-INF/jsp/_travail_info.jsp" %>
<%@ include file="/WEB-INF/jsp/_travail_lignes.jsp" %>
<%@ include file="/WEB-INF/jsp/_travail_paiements.jsp" %>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
