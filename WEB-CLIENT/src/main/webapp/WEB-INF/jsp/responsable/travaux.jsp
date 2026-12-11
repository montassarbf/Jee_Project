<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% Vector<Travail> travaux = (Vector<Travail>) request.getAttribute("travaux"); %>
<h1 class="page-title">Travaux du centre <%= ((((Responsable) user).getCentre().getNom()) == null ? "" : String.valueOf((((Responsable) user).getCentre().getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></h1>
<p class="page-sub">Suivez les travaux du centre. La validation est faite par les employés.</p>

<div class="table-wrap">
    <% if (travaux.isEmpty()) { %><div class="empty">Aucun travail enregistré.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Référence</th><th>Client</th><th>Type</th><th>État</th><th>Validation</th>
            <th class="num">Total</th><th class="num">Payé</th><th class="num">Reste</th><th></th></tr></thead>
        <tbody>
        <% for (Travail t : travaux) { %>
        <tr>
            <td><a class="ref" href="<%= chemin %>/detail/<%= t.getId() %>"><%= ((t.getReference()) == null ? "" : String.valueOf((t.getReference())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></a></td>
            <td><%= ((t.getClient().getNomComplet()) == null ? "" : String.valueOf((t.getClient().getNomComplet())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= t.getType().equals("COMPOSITE") ? "Composite" : "Simple" %></td>
            <td><%= "<span class=\"badge " + ((t.getStatut()) == StatutTravail.EN_ATTENTE ? "b-attente" : ((t.getStatut()) == StatutTravail.EN_COURS ? "b-cours" : ((t.getStatut()) == StatutTravail.PARTIELLEMENT_PAYE ? "b-partiel" : ((t.getStatut()) == StatutTravail.ENTIEREMENT_PAYE ? "b-paye" : ((t.getStatut()) == StatutTravail.TERMINE ? "b-termine" : ((t.getStatut()) == StatutTravail.LIVRE ? "b-livre" : "b-annule")))))) + "\">" + (t.getStatut()).getLabel() + "</span>" %></td>
            <td><%= t.estValide() ? ((t.getDateValidation()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((t.getDateValidation()))) : "<span class=\"muted\">En attente</span>" %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (t.getMontantTot())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (t.getMontantPaye())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (t.getSoldeRestant())) %></td>
            <td class="actions">
                <a class="btn-sm ghost" href="<%= chemin %>/detail/<%= t.getId() %>">Détails</a>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
