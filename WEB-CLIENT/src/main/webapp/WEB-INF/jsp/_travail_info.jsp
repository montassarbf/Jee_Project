<%@ page pageEncoding="UTF-8" %>
<%
    double pct = travail.getMontantTot() > 0 ? Math.min(100, travail.getMontantPaye() * 100 / travail.getMontantTot()) : 0;
%>
<div class="panel">
    <div class="detail-head">
        <div><span>Référence</span><strong><%= Util.esc(travail.getReference()) %></strong></div>
        <div><span>État</span><strong><%= Util.badge(travail.getStatut()) %></strong></div>
        <div><span>Type</span><strong><%= travail.getType().equals("COMPOSITE") ? "Travail composite" : "Travail simple" %></strong></div>
        <div><span>Client</span><strong><%= Util.esc(travail.getClient().getNomComplet()) %></strong></div>
        <div><span>Centre</span><strong><%= Util.esc(travail.getCentre().getNom()) %></strong></div>
        <div><span>Enregistré par</span><strong><%= travail.getEmploye() == null ? "Demande du client" : Util.esc(travail.getEmploye().getNomComplet()) %></strong></div>
        <div><span>Créé le</span><strong><%= Util.date(travail.getDateCreation()) %></strong></div>
        <% if (travail.getDateLivraison() != null) { %><div><span>Livré le</span><strong><%= Util.date(travail.getDateLivraison()) %></strong></div><% } %>
        <div><span>Validé le</span><strong><%= travail.estValide() ? Util.date(travail.getDateValidation()) : "Pas encore validé" %></strong></div>
    </div>
    <p style="margin-top:18px"><span class="muted">Description :</span> <%= Util.esc(travail.getDescription()) %></p>
    <% if (travail instanceof TravailSimple) { TravailSimple ts = (TravailSimple) travail; %>
    <p class="muted" style="margin-top:6px"><%= ts.getQuantite() %> × <%= Util.dt(ts.getTarifUnitaire()) %></p>
    <% } %>
    <% if (travail.getMontantTot() == 0 && travail.getStatut() != StatutTravail.ANNULE) { %>
    <p class="muted" style="margin-top:6px">Le prix unitaire sera fixé par l'employé lors de la validation.</p>
    <% } %>
</div>

<div class="stats">
    <div class="stat"><span>Montant total</span><strong><%= Util.dt(travail.getMontantTot()) %></strong></div>
    <div class="stat cyan"><span>Montant payé</span><strong><%= Util.dt(travail.getMontantPaye()) %></strong></div>
    <div class="stat"><span>Solde restant</span><strong><%= Util.dt(travail.getSoldeRestant()) %></strong></div>
</div>
<div class="progress" title="<%= (int) pct %> % payé"><div style="width:<%= (int) pct %>%"></div></div>
