<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    Vector<Travail> travaux = (Vector<Travail>) request.getAttribute("travaux");
    double soldeTotal = 0, payeTotal = 0;
    int enCours = 0;
    for (Travail t : travaux) {
        if (t.getStatut() != StatutTravail.ANNULE) {
            soldeTotal += t.getSoldeRestant();
            payeTotal += t.getMontantPaye();
        }
        if (t.estImpaye()) {
            enCours++;
        }
    }
%>
<h1 class="page-title">Bonjour <%= ((user.getPrenom()) == null ? "" : String.valueOf((user.getPrenom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></h1>
<p class="page-sub">Suivez l'état de vos travaux, vos paiements et votre solde restant.</p>

<div class="stats">
    <div class="stat"><span>Travaux en cours</span><strong><%= enCours %></strong></div>
    <div class="stat cyan"><span>Total payé</span><strong><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (payeTotal)) %></strong></div>
    <div class="stat"><span>Solde restant</span><strong><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (soldeTotal)) %></strong></div>
</div>

<div class="table-wrap">
    <% if (travaux.isEmpty()) { %>
    <div class="empty">Vous n'avez encore aucun travail. <a class="ref" href="<%= chemin %>/demande">Demander un travail</a></div>
    <% } else { %>
    <table class="table">
        <thead><tr><th>Référence</th><th>Description</th><th>Centre</th><th>État</th>
            <th class="num">Total</th><th class="num">Payé</th><th class="num">Solde</th><th></th></tr></thead>
        <tbody>
        <% for (Travail t : travaux) { %>
        <tr>
            <td><a class="ref" href="<%= chemin %>/detail/<%= t.getId() %>"><%= ((t.getReference()) == null ? "" : String.valueOf((t.getReference())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></a></td>
            <td><%= ((t.getDescription()) == null ? "" : String.valueOf((t.getDescription())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((t.getCentre().getNom()) == null ? "" : String.valueOf((t.getCentre().getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= "<span class=\"badge " + ((t.getStatut()) == StatutTravail.EN_ATTENTE ? "b-attente" : ((t.getStatut()) == StatutTravail.EN_COURS ? "b-cours" : ((t.getStatut()) == StatutTravail.PARTIELLEMENT_PAYE ? "b-partiel" : ((t.getStatut()) == StatutTravail.ENTIEREMENT_PAYE ? "b-paye" : ((t.getStatut()) == StatutTravail.TERMINE ? "b-termine" : ((t.getStatut()) == StatutTravail.LIVRE ? "b-livre" : "b-annule")))))) + "\">" + (t.getStatut()).getLabel() + "</span>" %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (t.getMontantTot())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (t.getMontantPaye())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (t.getSoldeRestant())) %></td>
            <td class="actions">
                <a class="btn-sm ghost" href="<%= chemin %>/detail/<%= t.getId() %>">Détails</a>
                <% if (t.getStatut() == StatutTravail.EN_ATTENTE && t.getMontantPaye() == 0) { %>
                <form method="post" action="<%= chemin %>" onsubmit="return confirm('Annuler ce travail ?');">
                    <input type="hidden" name="action" value="annulerTravail">
                    <input type="hidden" name="travailId" value="<%= t.getId() %>">
                    <button type="submit" class="btn-sm danger">Annuler</button>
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
