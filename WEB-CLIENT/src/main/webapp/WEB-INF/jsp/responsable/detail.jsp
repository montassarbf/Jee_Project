<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% boolean agirLignes = false; %>
<h1 class="page-title">Travail <%= Util.esc(travail.getReference()) %></h1>
<p class="page-sub"><a class="ref" href="<%= chemin %>?page=travaux">← Retour aux travaux</a></p>

<%@ include file="/WEB-INF/jsp/_travail_info.jsp" %>
<%@ include file="/WEB-INF/jsp/_travail_lignes.jsp" %>
<%@ include file="/WEB-INF/jsp/_travail_paiements.jsp" %>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
