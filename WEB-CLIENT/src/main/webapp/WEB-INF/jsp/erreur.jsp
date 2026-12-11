<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<div class="erreur-box">
    <h1 class="page-title">Une erreur est survenue</h1>
    <p class="page-sub"><%= (((String) request.getAttribute("erreurMessage")) == null ? "" : String.valueOf(((String) request.getAttribute("erreurMessage"))).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></p>
    <a class="btn-primary" style="text-decoration:none;display:inline-block" href="<%= chemin %>">Retour</a>
</div>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
