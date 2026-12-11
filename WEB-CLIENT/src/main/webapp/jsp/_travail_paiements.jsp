<%@ page pageEncoding="UTF-8" %>
<h2 class="section-title">Paiements enregistrés</h2>
<div class="table-wrap">
    <% if (travail.getPaiements().isEmpty()) { %>
    <div class="empty">Aucun paiement enregistré pour ce travail.</div>
    <% } else { %>
    <table class="table">
        <thead><tr><th>Référence</th><th>Date</th><th>Appliqué à</th><th>Mode</th><th class="num">Montant</th></tr></thead>
        <tbody>
        <% for (Paiement p : travail.getPaiements()) { %>
        <tr>
            <td><%= p.getReference() %></td>
            <td><%= ((p.getDate()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((p.getDate()))) %></td>
            <td><%= p.getNumeroLigne() == 0 ? "Ensemble du travail" : "Ligne " + p.getNumeroLigne() %></td>
            <td><%= p.estRemboursement() ? "Remboursement" : p.getMode().getLabel() %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (p.getMontant())) %></td>
        </tr>
        <% } %>
        </tbody>
        <tfoot><tr><td colspan="4">Total payé — solde restant : <%= String.format(java.util.Locale.FRANCE, "%.3f DT", (travail.getSoldeRestant())) %></td><td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (travail.getMontantPaye())) %></td></tr></tfoot>
    </table>
    <% } %>
</div>
