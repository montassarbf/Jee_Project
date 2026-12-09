<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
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
<h1 class="page-title">Bonjour <%= Util.esc(user.getPrenom()) %></h1>
<p class="page-sub">Suivez l'état de vos travaux, vos paiements et votre solde restant.</p>

<div class="stats">
    <div class="stat"><span>Travaux en cours</span><strong><%= enCours %></strong></div>
    <div class="stat cyan"><span>Total payé</span><strong><%= Util.dt(payeTotal) %></strong></div>
    <div class="stat"><span>Solde restant</span><strong><%= Util.dt(soldeTotal) %></strong></div>
</div>

<div class="table-wrap">
    <% if (travaux.isEmpty()) { %>
    <div class="empty">Vous n'avez encore aucun travail. <a class="ref" href="<%= chemin %>?page=demande">Demander un travail</a></div>
    <% } else { %>
    <table class="table">
        <thead><tr><th>Référence</th><th>Description</th><th>Centre</th><th>État</th>
            <th class="num">Total</th><th class="num">Payé</th><th class="num">Solde</th><th></th></tr></thead>
        <tbody>
        <% for (Travail t : travaux) { %>
        <tr>
            <td><a class="ref" href="<%= chemin %>?page=detail&id=<%= t.getId() %>"><%= Util.esc(t.getReference()) %></a></td>
            <td><%= Util.esc(t.getDescription()) %></td>
            <td><%= Util.esc(t.getCentre().getNom()) %></td>
            <td><%= Util.badge(t.getStatut()) %></td>
            <td class="num"><%= Util.dt(t.getMontantTot()) %></td>
            <td class="num"><%= Util.dt(t.getMontantPaye()) %></td>
            <td class="num"><%= Util.dt(t.getSoldeRestant()) %></td>
            <td class="actions">
                <a class="btn-sm ghost" href="<%= chemin %>?page=detail&id=<%= t.getId() %>">Détails</a>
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
