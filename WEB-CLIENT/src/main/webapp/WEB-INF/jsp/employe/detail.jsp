<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    boolean agirLignes = true;
    boolean peutDemarrer = travail.estValide()
            && (travail.getStatut() == StatutTravail.EN_ATTENTE || travail.getStatut() == StatutTravail.PARTIELLEMENT_PAYE);
    boolean peutPayer = !travail.estTermine() && travail.getStatut() != StatutTravail.ANNULE
            && travail.getMontantTot() > 0; // pas de paiement tant que le prix n'est pas fixé
    boolean peutLivrer = travail.getStatut() == StatutTravail.TERMINE;
    boolean peutAnnuler = !travail.estTermine() && travail.getStatut() != StatutTravail.ANNULE
            && travail.getMontantPaye() <= 0;
%>
<h1 class="page-title">Travail <%= ((travail.getReference()) == null ? "" : String.valueOf((travail.getReference())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></h1>
<p class="page-sub"><a class="ref" href="<%= chemin %>/travaux">← Retour aux travaux</a></p>

<% if (peutLivrer) { %>
<div class="panel" style="margin-bottom:18px;display:flex;align-items:center;justify-content:space-between;gap:16px;flex-wrap:wrap">
    <span>Le travail est entièrement payé : vous pouvez le remettre au client.</span>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="livrerTravail">
        <input type="hidden" name="travailId" value="<%= travail.getId() %>">
        <button type="submit" class="btn-primary">Marquer comme livré</button>
    </form>
</div>
<% } %>

<% if (peutDemarrer) { %>
<form method="post" action="<%= chemin %>" style="margin-bottom:18px">
    <input type="hidden" name="action" value="demarrerTravail">
    <input type="hidden" name="travailId" value="<%= travail.getId() %>">
    <button type="submit" class="btn-primary">Démarrer le traitement</button>
</form>
<% } else if (!travail.estValide() && travail.getStatut() != StatutTravail.ANNULE) { %>
<div class="panel" style="margin-bottom:18px">
    <h2>Valider le travail</h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="validerTravail">
        <input type="hidden" name="travailId" value="<%= travail.getId() %>">
        <% if (travail.getEmploye() == null) { %>
        <p class="hint" style="margin-bottom:14px">Ce travail est une demande du client : saisissez le prix unitaire avant de valider. Une ligne urgente est majorée de 50 % automatiquement.</p>
        <div class="form-grid">
            <% if (travail instanceof TravailComposite) {
                for (LigneTravail l : ((TravailComposite) travail).getLignes()) { %>
            <div class="field"><label>Ligne <%= l.getNumero() %> — <%= ((l.getDescription()) == null ? "" : String.valueOf((l.getDescription())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %> (<%= l.getPriorite().getLabel() %>) : prix unitaire (DT)</label>
                <input type="text" name="tarif" placeholder="Ex : 0.100" required></div>
            <%  }
            } else { %>
            <div class="field"><label>Prix unitaire par page (DT)</label>
                <input type="text" name="tarif" placeholder="Ex : 0.100" required></div>
            <% } %>
        </div>
        <% } %>
        <button type="submit" class="btn-primary">Valider le travail</button>
    </form>
</div>
<% } %>

<%@ include file="/WEB-INF/jsp/_travail_info.jsp" %>
<%@ include file="/WEB-INF/jsp/_travail_lignes.jsp" %>

<% if (peutPayer) { %>
<div class="panel" style="margin-top:24px">
    <h2>Enregistrer un paiement</h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="enregistrerPaiement">
        <input type="hidden" name="travailId" value="<%= travail.getId() %>">
        <div class="form-grid">
            <div class="field"><label>Appliquer à</label>
                <select name="numeroLigne">
                    <option value="0">Ensemble du travail (solde : <%= String.format(java.util.Locale.FRANCE, "%.3f DT", (travail.getSoldeRestant())) %>)</option>
                    <% if (travail instanceof TravailComposite) {
                        for (LigneTravail l : ((TravailComposite) travail).getLignes()) {
                            if (l.getSoldeRestant() > 0) { %>
                    <option value="<%= l.getNumero() %>">Ligne <%= l.getNumero() %> — <%= ((l.getDescription()) == null ? "" : String.valueOf((l.getDescription())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %> (reste <%= String.format(java.util.Locale.FRANCE, "%.3f DT", (l.getSoldeRestant())) %>)</option>
                    <%      }
                        }
                    } %>
                </select></div>
            <div class="field"><label>Montant (DT)</label><input type="text" name="montant" value="<%= travail.getSoldeRestant() %>" required></div>
            <div class="field"><label>Mode de paiement</label>
                <select name="mode">
                    <% for (ModePaiement m : ModePaiement.values()) { %><option value="<%= m.name() %>"><%= m.getLabel() %></option><% } %>
                </select></div>
        </div>
        <button type="submit" class="btn-primary">Enregistrer le paiement</button>
        <p class="hint">Un paiement global est réparti automatiquement ligne par ligne, en commençant par la première ligne non soldée. Quand le solde atteint 0, le travail passe à « Terminé » et le score de fidélité du client est mis à jour.</p>
    </form>
</div>
<% } %>

<%@ include file="/WEB-INF/jsp/_travail_paiements.jsp" %>

<% if (peutAnnuler) { %>
<form method="post" action="<%= chemin %>" style="margin-top:22px"
      onsubmit="return confirm('Annuler ce travail ?');">
    <input type="hidden" name="action" value="annulerTravail">
    <input type="hidden" name="travailId" value="<%= travail.getId() %>">
    <button type="submit" class="btn-sm danger">Annuler ce travail</button>
</form>
<% } %>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
