<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    Vector<Paiement> paiements = (Vector<Paiement>) request.getAttribute("paiements");
    Vector<Travail> travaux = (Vector<Travail>) request.getAttribute("travaux");
    double totalPaiements = 0, resteTotal = 0;
    for (Paiement p : paiements) {
        totalPaiements += p.getMontant();
    }
    for (Travail t : travaux) {
        if (t.getStatut() != StatutTravail.ANNULE) {
            resteTotal += t.getSoldeRestant();
        }
    }
%>
<h1 class="page-title">Contrôle des paiements</h1>
<p class="page-sub">Comparez les paiements reçus avec les montants attendus pour chaque travail.</p>

<div class="stats">
    <div class="stat cyan"><span>Paiements reçus</span><strong><%= Util.dt(totalPaiements) %></strong></div>
    <div class="stat"><span>Reste à encaisser</span><strong><%= Util.dt(resteTotal) %></strong></div>
    <div class="stat"><span>Nombre de paiements</span><strong><%= paiements.size() %></strong></div>
</div>

<h2 class="section-title">Soldes par travail</h2>
<div class="table-wrap">
    <% if (travaux.isEmpty()) { %><div class="empty">Aucun travail.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Référence</th><th>Client</th><th>État</th><th class="num">Attendu</th><th class="num">Reçu</th><th class="num">Reste</th></tr></thead>
        <tbody>
        <% for (Travail t : travaux) { %>
        <tr>
            <td><a class="ref" href="<%= chemin %>?page=detail&id=<%= t.getId() %>"><%= Util.esc(t.getReference()) %></a></td>
            <td><%= Util.esc(t.getClient().getNomComplet()) %></td>
            <td><%= Util.badge(t.getStatut()) %></td>
            <td class="num"><%= Util.dt(t.getMontantTot()) %></td>
            <td class="num"><%= Util.dt(t.getMontantPaye()) %></td>
            <td class="num"><%= Util.dt(t.getSoldeRestant()) %></td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>

<h2 class="section-title">Tous les paiements</h2>
<div class="table-wrap">
    <% if (paiements.isEmpty()) { %><div class="empty">Aucun paiement.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Paiement</th><th>Date</th><th>Travail</th><th>Appliqué à</th><th>Mode</th><th class="num">Montant</th></tr></thead>
        <tbody>
        <% for (Paiement p : paiements) { %>
        <tr>
            <td><%= p.getReference() %></td>
            <td><%= Util.date(p.getDate()) %></td>
            <td><%= Util.esc(p.getReferenceTravail()) %></td>
            <td><%= p.getNumeroLigne() == 0 ? "Ensemble du travail" : "Ligne " + p.getNumeroLigne() %></td>
            <td><%= p.getMode().getLabel() %></td>
            <td class="num"><%= Util.dt(p.getMontant()) %></td>
        </tr>
        <% } %>
        </tbody>
        <tfoot><tr><td colspan="5">Total</td><td class="num"><%= Util.dt(totalPaiements) %></td></tr></tfoot>
    </table>
    <% } %>
</div>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
