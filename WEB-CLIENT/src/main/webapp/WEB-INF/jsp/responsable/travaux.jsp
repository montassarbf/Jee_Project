<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% Vector<Travail> travaux = (Vector<Travail>) request.getAttribute("travaux"); %>
<h1 class="page-title">Travaux du centre <%= Util.esc(((Responsable) user).getCentre().getNom()) %></h1>
<p class="page-sub">Validez les travaux enregistrés par vos employés : un travail doit être validé avant de démarrer.</p>

<div class="table-wrap">
    <% if (travaux.isEmpty()) { %><div class="empty">Aucun travail enregistré.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Référence</th><th>Client</th><th>Type</th><th>État</th><th>Validation</th>
            <th class="num">Total</th><th class="num">Payé</th><th class="num">Reste</th><th></th></tr></thead>
        <tbody>
        <% for (Travail t : travaux) { %>
        <tr>
            <td><a class="ref" href="<%= chemin %>?page=detail&id=<%= t.getId() %>"><%= Util.esc(t.getReference()) %></a></td>
            <td><%= Util.esc(t.getClient().getNomComplet()) %></td>
            <td><%= t.getType().equals("COMPOSITE") ? "Composite" : "Simple" %></td>
            <td><%= Util.badge(t.getStatut()) %></td>
            <td><%= t.estValide() ? Util.date(t.getDateValidation()) : "<span class=\"muted\">En attente</span>" %></td>
            <td class="num"><%= Util.dt(t.getMontantTot()) %></td>
            <td class="num"><%= Util.dt(t.getMontantPaye()) %></td>
            <td class="num"><%= Util.dt(t.getSoldeRestant()) %></td>
            <td class="actions">
                <a class="btn-sm ghost" href="<%= chemin %>?page=detail&id=<%= t.getId() %>">Détails</a>
                <% if (!t.estValide() && t.getStatut() != StatutTravail.ANNULE) { %>
                <form method="post" action="<%= chemin %>">
                    <input type="hidden" name="action" value="validerTravail">
                    <input type="hidden" name="travailId" value="<%= t.getId() %>">
                    <input type="hidden" name="retour" value="travaux">
                    <button type="submit" class="btn-sm">Valider</button>
                </form>
                <% } %>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
