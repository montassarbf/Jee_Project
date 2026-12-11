<%@ page pageEncoding="UTF-8" %>
<%
    double pct = travail.getMontantTot() > 0 ? Math.min(100, travail.getMontantPaye() * 100 / travail.getMontantTot()) : 0;
%>
<div class="panel">
    <div class="detail-head">
        <div><span>Référence</span><strong><%= ((travail.getReference()) == null ? "" : String.valueOf((travail.getReference())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></strong></div>
        <div><span>État</span><strong><%= "<span class=\"badge " + ((travail.getStatut()) == StatutTravail.EN_ATTENTE ? "b-attente" : ((travail.getStatut()) == StatutTravail.EN_COURS ? "b-cours" : ((travail.getStatut()) == StatutTravail.PARTIELLEMENT_PAYE ? "b-partiel" : ((travail.getStatut()) == StatutTravail.ENTIEREMENT_PAYE ? "b-paye" : ((travail.getStatut()) == StatutTravail.TERMINE ? "b-termine" : ((travail.getStatut()) == StatutTravail.LIVRE ? "b-livre" : "b-annule")))))) + "\">" + (travail.getStatut()).getLabel() + "</span>" %></strong></div>
        <div><span>Type</span><strong><%= travail.getType().equals("COMPOSITE") ? "Travail composite" : "Travail simple" %></strong></div>
        <div><span>Client</span><strong><%= ((travail.getClient().getNomComplet()) == null ? "" : String.valueOf((travail.getClient().getNomComplet())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></strong></div>
        <div><span>Centre</span><strong><%= ((travail.getCentre().getNom()) == null ? "" : String.valueOf((travail.getCentre().getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></strong></div>
        <div><span>Enregistré par</span><strong><%= travail.getEmploye() == null ? "Demande du client" : ((travail.getEmploye().getNomComplet()) == null ? "" : String.valueOf((travail.getEmploye().getNomComplet())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></strong></div>
        <div><span>Créé le</span><strong><%= ((travail.getDateCreation()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((travail.getDateCreation()))) %></strong></div>
        <% if (travail.getDateLivraison() != null) { %><div><span>Livré le</span><strong><%= ((travail.getDateLivraison()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((travail.getDateLivraison()))) %></strong></div><% } %>
        <div><span>Validé le</span><strong><%= travail.estValide() ? ((travail.getDateValidation()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((travail.getDateValidation()))) : "Pas encore validé" %></strong></div>
    </div>
    <p style="margin-top:18px"><span class="muted">Description :</span> <%= ((travail.getDescription()) == null ? "" : String.valueOf((travail.getDescription())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></p>
    <% if (travail instanceof TravailSimple) { TravailSimple ts = (TravailSimple) travail; %>
    <p class="muted" style="margin-top:6px"><%= ts.getQuantite() %> × <%= String.format(java.util.Locale.FRANCE, "%.3f DT", (ts.getTarifUnitaire())) %></p>
    <% } %>
    <% if (travail.getMontantTot() == 0 && travail.getStatut() != StatutTravail.ANNULE) { %>
    <p class="muted" style="margin-top:6px">Le prix unitaire sera fixé par l'employé lors de la validation.</p>
    <% } %>
</div>

<div class="stats">
    <div class="stat"><span>Montant total</span><strong><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (travail.getMontantTot())) %></strong></div>
    <div class="stat cyan"><span>Montant payé</span><strong><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (travail.getMontantPaye())) %></strong></div>
    <div class="stat"><span>Solde restant</span><strong><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (travail.getSoldeRestant())) %></strong></div>
</div>
<div class="progress" title="<%= (int) pct %> % payé"><div style="width:<%= (int) pct %>%"></div></div>
