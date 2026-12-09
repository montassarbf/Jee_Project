<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<div class="erreur-box">
    <h1 class="page-title">Une erreur est survenue</h1>
    <p class="page-sub"><%= Util.esc((String) request.getAttribute("erreurMessage")) %></p>
    <a class="btn-primary" style="text-decoration:none;display:inline-block" href="<%= chemin %>">Retour</a>
</div>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
