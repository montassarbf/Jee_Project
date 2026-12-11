<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    Vector<RapportCentre> rapport = (Vector<RapportCentre>) request.getAttribute("rapport");
    int nbTravaux = 0, nbTermines = 0, nbLivres = 0;
    double facture = 0, encaisse = 0;
    for (RapportCentre r : rapport) {
        nbTravaux += r.getNbTravaux();
        nbTermines += r.getNbTermines();
        nbLivres += r.getNbLivres();
        facture += r.getTotalFacture();
        encaisse += r.getTotalEncaisse();
    }
%>
<div style="display:flex;justify-content:space-between;align-items:flex-start;gap:16px;flex-wrap:wrap">
    <div>
        <h1 class="page-title">Rapport consolidé</h1>
        <p class="page-sub">Activité globale de tous les centres (travaux annulés exclus).</p>
    </div>
    <a class="btn-primary" style="text-decoration:none" href="<%= chemin %>/rapports?format=csv">Télécharger (CSV)</a>
</div>

<div class="stats">
    <div class="stat"><span>Travaux</span><strong><%= nbTravaux %></strong></div>
    <div class="stat cyan"><span>Travaux terminés</span><strong><%= nbTermines %></strong></div>
    <div class="stat"><span>Travaux livrés</span><strong><%= nbLivres %></strong></div>
    <div class="stat"><span>Total facturé</span><strong><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (facture)) %></strong></div>
    <div class="stat cyan"><span>Total encaissé</span><strong><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (encaisse)) %></strong></div>
</div>

<div class="table-wrap">
    <% if (rapport.isEmpty()) { %><div class="empty">Aucun centre.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Centre</th><th>Ville</th><th class="num">Travaux</th><th class="num">Terminés</th><th class="num">Livrés</th>
            <th class="num">Facturé</th><th class="num">Encaissé</th><th class="num">Reste à encaisser</th></tr></thead>
        <tbody>
        <% for (RapportCentre r : rapport) { %>
        <tr>
            <td><strong><%= ((r.getCentre().getNom()) == null ? "" : String.valueOf((r.getCentre().getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></strong></td>
            <td><%= ((r.getCentre().getVille()) == null ? "" : String.valueOf((r.getCentre().getVille())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td class="num"><%= r.getNbTravaux() %></td>
            <td class="num"><%= r.getNbTermines() %></td>
            <td class="num"><%= r.getNbLivres() %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (r.getTotalFacture())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (r.getTotalEncaisse())) %></td>
            <td class="num"><%= String.format(java.util.Locale.FRANCE, "%.3f DT", (r.getResteAEncaisser())) %></td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
