<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    Vector<Centre> centres = (Vector<Centre>) request.getAttribute("centres");
    Centre edit = (Centre) request.getAttribute("centreEdit");
%>
<h1 class="page-title">Gestion des centres</h1>
<p class="page-sub">Créer, modifier ou supprimer les centres de photocopie.</p>

<div class="panel">
    <% if (edit == null) { %>
    <h2>Nouveau centre</h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="creerCentre">
        <div class="form-grid">
            <div class="field"><label>Code (ex : SFX)</label><input type="text" name="code" required maxlength="6"></div>
            <div class="field"><label>Nom</label><input type="text" name="nom" required></div>
            <div class="field"><label>Ville</label><input type="text" name="ville" required></div>
            <div class="field"><label>Adresse</label><input type="text" name="adresse"></div>
            <div class="field"><label>Téléphone</label><input type="text" name="telephone"></div>
        </div>
        <button type="submit" class="btn-primary">Créer le centre</button>
    </form>
    <% } else { %>
    <h2>Modifier le centre <%= Util.esc(edit.getCode()) %></h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="modifierCentre">
        <input type="hidden" name="id" value="<%= edit.getId() %>">
        <div class="form-grid">
            <div class="field"><label>Nom</label><input type="text" name="nom" required value="<%= Util.esc(edit.getNom()) %>"></div>
            <div class="field"><label>Ville</label><input type="text" name="ville" required value="<%= Util.esc(edit.getVille()) %>"></div>
            <div class="field"><label>Adresse</label><input type="text" name="adresse" value="<%= Util.esc(edit.getAdresse()) %>"></div>
            <div class="field"><label>Téléphone</label><input type="text" name="telephone" value="<%= Util.esc(edit.getTelephone()) %>"></div>
            <div class="field"><label><input type="checkbox" name="actif" style="width:auto;height:auto" <%= edit.isActif() ? "checked" : "" %>> Centre actif</label></div>
        </div>
        <div class="form-actions">
            <button type="submit" class="btn-primary">Enregistrer</button>
            <a class="btn-sm ghost" href="<%= chemin %>?page=centres">Annuler</a>
        </div>
    </form>
    <% } %>
</div>

<div class="table-wrap">
    <% if (centres.isEmpty()) { %><div class="empty">Aucun centre.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Code</th><th>Nom</th><th>Ville</th><th>Adresse</th><th>Téléphone</th><th>État</th><th></th></tr></thead>
        <tbody>
        <% for (Centre c : centres) { %>
        <tr>
            <td><strong><%= Util.esc(c.getCode()) %></strong></td>
            <td><%= Util.esc(c.getNom()) %></td>
            <td><%= Util.esc(c.getVille()) %></td>
            <td><%= Util.esc(c.getAdresse()) %></td>
            <td><%= Util.esc(c.getTelephone()) %></td>
            <td><span class="badge <%= c.isActif() ? "b-actif" : "b-inactif" %>"><%= c.isActif() ? "Actif" : "Fermé" %></span></td>
            <td class="actions">
                <a class="btn-sm ghost" href="<%= chemin %>?page=centres&edit=<%= c.getId() %>">Modifier</a>
                <form method="post" action="<%= chemin %>" onsubmit="return confirm('Supprimer ce centre ?');">
                    <input type="hidden" name="action" value="supprimerCentre">
                    <input type="hidden" name="id" value="<%= c.getId() %>">
                    <button type="submit" class="btn-sm danger">Supprimer</button>
                </form>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
