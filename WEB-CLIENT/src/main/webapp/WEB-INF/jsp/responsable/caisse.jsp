<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    CaisseJournaliere caisse = (CaisseJournaliere) request.getAttribute("caisse");
    String jour = (String) request.getAttribute("jour");
    Vector<Travail> travaux = (Vector<Travail>) request.getAttribute("travaux");
    double resteTotal = 0;
    for (Travail t : travaux) {
        if (t.getStatut() != StatutTravail.ANNULE) {
            resteTotal += t.getSoldeRestant();
        }
    }
%>
<h1 class="page-title">Caisse journalière</h1>
<p class="page-sub">Total des paiements reçus par le centre pour la journée choisie.</p>

<form method="get" action="<%= chemin %>" class="inline-form" style="margin-bottom:22px">
    <input type="hidden" name="page" value="caisse">
    <div class="field sm"><label>Date</label><input type="date" name="jour" value="<%= Util.esc(jour) %>" required></div>
    <button type="submit" class="btn-sm">Afficher</button>
</form>

<div class="stats">
    <div class="stat cyan"><span>Total encaissé</span><strong><%= Util.dt(caisse.getTotalEncaisse()) %></strong></div>
    <div class="stat"><span>Dont travaux terminés</span><strong><%= Util.dt(caisse.getTotalTravauxTermines()) %></strong></div>
    <div class="stat"><span>Nombre de paiements</span><strong><%= caisse.getNombrePaiements() %></strong></div>
    <div class="stat"><span>Reste à encaisser</span><strong><%= Util.dt(resteTotal) %></strong></div>
    <div class="stat">
        <span>État de la caisse</span>
        <strong><span class="badge <%= caisse.getStatut() == StatutCaisse.VERIFIEE ? "b-paye" : "b-partiel" %>"><%= caisse.getStatut().getLabel() %></span></strong>
        <% if (caisse.getDateVerification() != null && caisse.getStatut() == StatutCaisse.VERIFIEE) { %>
        <span style="margin-top:6px">le <%= Util.date(caisse.getDateVerification()) %></span>
        <% } %>
    </div>
</div>

<% if (caisse.getStatut() != StatutCaisse.VERIFIEE && caisse.getNombrePaiements() > 0) { %>
<form method="post" action="<%= chemin %>" style="margin-bottom:18px">
    <input type="hidden" name="action" value="verifierCaisse">
    <input type="hidden" name="jour" value="<%= Util.esc(jour) %>">
    <button type="submit" class="btn-primary">Vérifier la caisse</button>
</form>
<% } %>

<div class="table-wrap">
    <% if (caisse.getPaiements().isEmpty()) { %><div class="empty">Aucun paiement enregistré ce jour-là.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Paiement</th><th>Heure</th><th>Travail</th><th>Appliqué à</th><th>Mode</th><th class="num">Montant</th></tr></thead>
        <tbody>
        <% for (Paiement p : caisse.getPaiements()) { %>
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
        <tfoot><tr><td colspan="5">Total de la journée</td><td class="num"><%= Util.dt(caisse.getTotalEncaisse()) %></td></tr></tfoot>
    </table>
    <% } %>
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

<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
