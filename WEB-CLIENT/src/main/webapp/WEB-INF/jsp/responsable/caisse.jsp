<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    CaisseJournaliere caisse = (CaisseJournaliere) request.getAttribute("caisse");
    String jour = (String) request.getAttribute("jour");
    Vector<Travail> travaux = (Vector<Travail>) request.getAttribute("travaux");
    Vector<Paiement> paiements = (Vector<Paiement>) request.getAttribute("paiements");
    String du = (String) request.getAttribute("du");
    String au = (String) request.getAttribute("au");
    String modeFiltre = (String) request.getAttribute("mode");
    String q = (String) request.getAttribute("q");
    double resteTotal = 0;
    for (Travail t : travaux) {
        if (t.getStatut() != StatutTravail.ANNULE) {
            resteTotal += t.getSoldeRestant();
        }
    }
    double totalFiltre = 0;
    for (Paiement p : paiements) {
        totalFiltre += p.getMontant();
    }
    // lien de téléchargement : mêmes filtres que ceux affichés
    String lienCsv = chemin + "/caisse?format=csv&du=" + java.net.URLEncoder.encode(du, "UTF-8")
            + "&au=" + java.net.URLEncoder.encode(au, "UTF-8")
            + "&mode=" + java.net.URLEncoder.encode(modeFiltre, "UTF-8")
            + "&q=" + java.net.URLEncoder.encode(q, "UTF-8");
%>
<h1 class="page-title">Caisse journalière</h1>
<p class="page-sub">Total des paiements reçus par le centre pour la journée choisie.</p>

<form method="get" action="<%= chemin %>/caisse" class="inline-form" style="margin-bottom:22px">
    <div class="field sm"><label>Date</label><input type="date" name="jour" value="<%= ((jour) == null ? "" : String.valueOf((jour)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>" required></div>
    <button type="submit" class="btn-sm">Afficher</button>
</form>

<div class="stats">
    <div class="stat cyan"><span>Total encaissé</span><strong><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (caisse.getTotalEncaisse())) %></strong></div>
    <div class="stat"><span>Dont travaux terminés</span><strong><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (caisse.getTotalTravauxTermines())) %></strong></div>
    <div class="stat"><span>Nombre de paiements</span><strong><%= caisse.getNombrePaiements() %></strong></div>
    <div class="stat"><span>Reste à encaisser</span><strong><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (resteTotal)) %></strong></div>
    <div class="stat">
        <span>État de la caisse</span>
        <strong><span class="badge <%= caisse.getStatut() == StatutCaisse.VERIFIEE ? "b-paye" : "b-partiel" %>"><%= caisse.getStatut().getLabel() %></span></strong>
        <% if (caisse.getDateVerification() != null && caisse.getStatut() == StatutCaisse.VERIFIEE) { %>
        <span style="margin-top:6px">le <%= ((caisse.getDateVerification()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((caisse.getDateVerification()))) %></span>
        <% } %>
    </div>
</div>

<% if (caisse.getStatut() != StatutCaisse.VERIFIEE && caisse.getNombrePaiements() > 0) { %>
<form method="post" action="<%= chemin %>" style="margin-bottom:18px">
    <input type="hidden" name="action" value="verifierCaisse">
    <input type="hidden" name="jour" value="<%= ((jour) == null ? "" : String.valueOf((jour)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>">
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
            <td><%= ((p.getDate()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((p.getDate()))) %></td>
            <td><%= ((p.getReferenceTravail()) == null ? "" : String.valueOf((p.getReferenceTravail())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= p.getNumeroLigne() == 0 ? "Ensemble du travail" : "Ligne " + p.getNumeroLigne() %></td>
            <td><%= p.estRemboursement() ? "Remboursement" : p.getMode().getLabel() %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (p.getMontant())) %></td>
        </tr>
        <% } %>
        </tbody>
        <tfoot><tr><td colspan="5">Total de la journée</td><td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (caisse.getTotalEncaisse())) %></td></tr></tfoot>
    </table>
    <% } %>
</div>

<h2 class="section-title">Historique des paiements</h2>
<form method="get" action="<%= chemin %>/caisse" class="panel">
    <input type="hidden" name="jour" value="<%= ((jour) == null ? "" : String.valueOf((jour)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>">
    <div class="form-grid">
        <div class="field sm"><label>Du</label><input type="date" name="du" value="<%= ((du) == null ? "" : String.valueOf((du)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
        <div class="field sm"><label>Au</label><input type="date" name="au" value="<%= ((au) == null ? "" : String.valueOf((au)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
        <div class="field sm"><label>Mode de paiement</label>
            <select name="mode">
                <option value="">Tous les modes</option>
                <% for (ModePaiement m : ModePaiement.values()) { %>
                <option value="<%= m.name() %>" <%= m.name().equals(modeFiltre) ? "selected" : "" %>><%= m.getLabel() %></option>
                <% } %>
            </select></div>
        <div class="field sm"><label>Recherche (travail, client, paiement)</label><input type="text" name="q" value="<%= ((q) == null ? "" : String.valueOf((q)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>" placeholder="Ex : TRV-MON-0010 ou Ahmed"></div>
    </div>
    <div class="form-actions">
        <button type="submit" class="btn-sm">Filtrer</button>
        <a class="btn-sm ghost" href="<%= chemin %>/caisse?jour=<%= ((jour) == null ? "" : String.valueOf((jour)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>">Réinitialiser</a>
        <a class="btn-sm cyan" href="<%= lienCsv %>">Télécharger (CSV)</a>
    </div>
</form>

<div class="table-wrap">
    <% if (paiements.isEmpty()) { %><div class="empty">Aucun paiement ne correspond à ces filtres.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Paiement</th><th>Date</th><th>Travail</th><th>Client</th><th>Appliqué à</th><th>Mode</th><th class="num">Montant</th></tr></thead>
        <tbody>
        <% for (Paiement p : paiements) { %>
        <tr>
            <td><%= p.getReference() %></td>
            <td><%= ((p.getDate()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((p.getDate()))) %></td>
            <td><%= ((p.getReferenceTravail()) == null ? "" : String.valueOf((p.getReferenceTravail())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((p.getNomClient()) == null ? "" : String.valueOf((p.getNomClient())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= p.getNumeroLigne() == 0 ? "Ensemble du travail" : "Ligne " + p.getNumeroLigne() %></td>
            <td><%= p.estRemboursement() ? "Remboursement" : p.getMode().getLabel() %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (p.getMontant())) %></td>
        </tr>
        <% } %>
        </tbody>
        <tfoot><tr><td colspan="6"><%= paiements.size() %> paiement(s) — total</td><td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (totalFiltre)) %></td></tr></tfoot>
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
            <td><a class="ref" href="<%= chemin %>/detail/<%= t.getId() %>"><%= ((t.getReference()) == null ? "" : String.valueOf((t.getReference())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></a></td>
            <td><%= ((t.getClient().getNomComplet()) == null ? "" : String.valueOf((t.getClient().getNomComplet())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= "<span class=\"badge " + ((t.getStatut()) == StatutTravail.EN_ATTENTE ? "b-attente" : ((t.getStatut()) == StatutTravail.EN_COURS ? "b-cours" : ((t.getStatut()) == StatutTravail.PARTIELLEMENT_PAYE ? "b-partiel" : ((t.getStatut()) == StatutTravail.ENTIEREMENT_PAYE ? "b-paye" : ((t.getStatut()) == StatutTravail.TERMINE ? "b-termine" : ((t.getStatut()) == StatutTravail.LIVRE ? "b-livre" : "b-annule")))))) + "\">" + (t.getStatut()).getLabel() + "</span>" %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (t.getMontantTot())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (t.getMontantPaye())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (t.getSoldeRestant())) %></td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>

<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
