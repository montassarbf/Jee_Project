<%@ page pageEncoding="UTF-8" %>
<%-- Nécessite : Travail travail, boolean agirLignes (true pour l'employé : bouton "Démarrer") --%>
<% if (travail instanceof TravailComposite) { TravailComposite tc = (TravailComposite) travail; %>
<h2 class="section-title">Lignes du travail <span class="muted" style="font-weight:400">(les lignes urgentes sont traitées en priorité)</span></h2>
<div class="table-wrap">
    <table class="table">
        <thead>
        <tr>
            <th>N°</th><th>Description</th><th>Priorité</th><th class="num">Qté</th>
            <th class="num">Tarif unitaire</th><th class="num">Tarif appliqué</th>
            <th class="num">Montant</th><th class="num">Payé</th><th>État</th>
            <% if (agirLignes) { %><th></th><% } %>
        </tr>
        </thead>
        <tbody>
        <% for (LigneTravail l : tc.getLignesParPriorite()) { %>
        <tr>
            <td><%= l.getNumero() %></td>
            <td><%= ((l.getDescription()) == null ? "" : String.valueOf((l.getDescription())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><span class="badge <%= l.getPriorite() == Priorite.URGENTE ? "b-urgent" : "b-normal" %>"><%= l.getPriorite().getLabel() %></span></td>
            <td class="num"><%= l.getQuantite() %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (l.getTarifUnitaire())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (l.getTarifApplique())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (l.getMontantTot())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (l.getMontantPaye())) %></td>
            <td><%= "<span class=\"badge " + ((l.getStatut()) == StatutTravail.EN_ATTENTE ? "b-attente" : ((l.getStatut()) == StatutTravail.EN_COURS ? "b-cours" : ((l.getStatut()) == StatutTravail.PARTIELLEMENT_PAYE ? "b-partiel" : ((l.getStatut()) == StatutTravail.ENTIEREMENT_PAYE ? "b-paye" : ((l.getStatut()) == StatutTravail.TERMINE ? "b-termine" : ((l.getStatut()) == StatutTravail.LIVRE ? "b-livre" : "b-annule")))))) + "\">" + (l.getStatut()).getLabel() + "</span>" %></td>
            <% if (agirLignes) { %>
            <td>
                <% if (travail.estValide() && (l.getStatut() == StatutTravail.EN_ATTENTE || l.getStatut() == StatutTravail.PARTIELLEMENT_PAYE)) { %>
                <form method="post" action="<%= chemin %>">
                    <input type="hidden" name="action" value="demarrerLigne">
                    <input type="hidden" name="travailId" value="<%= travail.getId() %>">
                    <input type="hidden" name="numeroLigne" value="<%= l.getNumero() %>">
                    <button type="submit" class="btn-sm ghost">Démarrer</button>
                </form>
                <% } %>
            </td>
            <% } %>
        </tr>
        <% } %>
        </tbody>
        <tfoot>
        <tr><td colspan="6">Total</td><td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (tc.getMontantTot())) %></td><td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (tc.getMontantPaye())) %></td><td colspan="<%= agirLignes ? 2 : 1 %>"></td></tr>
        </tfoot>
    </table>
</div>
<% } %>
