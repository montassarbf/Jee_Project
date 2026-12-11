<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% CompteFidelite compte = (CompteFidelite) request.getAttribute("compte"); %>
<h1 class="page-title">Mon score de fidélité</h1>
<p class="page-sub">Vous gagnez 10 points par dinar payé, dès qu'un travail est entièrement payé.</p>

<div class="fidelite-hero">
    <div>
        <div class="score"><%= compte.getScore() %></div>
        <small>points</small>
    </div>
    <span class="niveau">Niveau <%= compte.getNiveau().getLabel() %></span>
    <small style="margin-left:auto;max-width:260px">Bronze : moins de 100 points · Argent : à partir de 100 · Or : à partir de 500</small>
</div>

<h2 class="section-title">Historique des points</h2>
<div class="table-wrap">
    <% if (compte.getMouvements().isEmpty()) { %><div class="empty">Aucun point gagné pour le moment.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Date</th><th>Travail</th><th class="num">Points</th></tr></thead>
        <tbody>
        <% for (MouvementFidelite m : compte.getMouvements()) { %>
        <tr>
            <td><%= ((m.getDateMvt()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((m.getDateMvt()))) %></td>
            <td><%= ((m.getReferenceTravail()) == null ? "" : String.valueOf((m.getReferenceTravail())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td class="num">+ <%= m.getPoints() %></td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
