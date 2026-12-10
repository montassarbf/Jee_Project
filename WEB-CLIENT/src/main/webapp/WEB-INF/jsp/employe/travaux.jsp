<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% Vector<Travail> travaux = (Vector<Travail>) request.getAttribute("travaux"); %>
<div style="display:flex;justify-content:space-between;align-items:flex-start;gap:16px;flex-wrap:wrap">
    <div>
        <h1 class="page-title">Travaux du centre <%= Util.esc(((Employe) user).getCentre().getNom()) %></h1>
        <p class="page-sub">Suivez l'exécution des travaux et enregistrez les paiements.</p>
    </div>
    <a class="btn-primary" style="text-decoration:none" href="<%= chemin %>?page=nouveau">+ Nouveau travail</a>
</div>

<div class="table-wrap">
    <% if (travaux.isEmpty()) { %><div class="empty">Aucun travail enregistré.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Référence</th><th>Client</th><th>Description</th><th>Type</th><th>État</th><th>Validation</th>
            <th class="num">Total</th><th class="num">Payé</th><th class="num">Reste</th><th></th></tr></thead>
        <tbody>
        <% for (Travail t : travaux) { %>
        <tr>
            <td><a class="ref" href="<%= chemin %>?page=detail&id=<%= t.getId() %>"><%= Util.esc(t.getReference()) %></a></td>
            <td><%= Util.esc(t.getClient().getNomComplet()) %></td>
            <td><%= Util.esc(t.getDescription()) %></td>
            <td><%= t.getType().equals("COMPOSITE") ? "Composite" : "Simple" %></td>
            <td><%= Util.badge(t.getStatut()) %></td>
            <td><%= t.estValide() ? "Validé" : "<span class=\"muted\">À valider</span>" %></td>
            <td class="num"><%= Util.dt(t.getMontantTot()) %></td>
            <td class="num"><%= Util.dt(t.getMontantPaye()) %></td>
            <td class="num"><%= Util.dt(t.getSoldeRestant()) %></td>
            <td><a class="btn-sm ghost" href="<%= chemin %>?page=detail&id=<%= t.getId() %>">Ouvrir</a></td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
