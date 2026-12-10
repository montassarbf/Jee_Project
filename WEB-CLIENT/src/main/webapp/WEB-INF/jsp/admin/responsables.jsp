<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    Vector<Responsable> responsables = (Vector<Responsable>) request.getAttribute("responsables");
    Vector<Centre> centres = (Vector<Centre>) request.getAttribute("centres");
    // centres qui n'ont pas encore de responsable
    Vector<Centre> libres = new Vector<Centre>();
    for (Centre c : centres) {
        boolean pris = false;
        for (Responsable r : responsables) {
            if (r.getCentre().getId() == c.getId()) {
                pris = true;
            }
        }
        if (!pris) {
            libres.add(c);
        }
    }
%>
<h1 class="page-title">Gestion des responsables</h1>
<p class="page-sub">Chaque centre est administré par un seul responsable.</p>

<div class="panel">
    <h2>Nouveau responsable</h2>
    <% if (libres.isEmpty()) { %>
    <p class="muted">Tous les centres ont déjà un responsable.</p>
    <% } else { %>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="creerResponsable">
        <div class="form-grid">
            <div class="field"><label>Centre</label>
                <select name="centreId" required>
                    <% for (Centre c : libres) { %><option value="<%= c.getId() %>"><%= Util.esc(c.getNom()) %></option><% } %>
                </select></div>
            <div class="field"><label>Nom</label><input type="text" name="nom" required></div>
            <div class="field"><label>Prénom</label><input type="text" name="prenom" required></div>
            <div class="field"><label>E-mail</label><input type="email" name="email" required></div>
            <div class="field"><label>Téléphone</label><input type="text" name="telephone"></div>
            <div class="field"><label>Mot de passe (6 car. min.)</label><input type="password" name="mdp" required minlength="6"></div>
        </div>
        <button type="submit" class="btn-primary">Créer le responsable</button>
    </form>
    <% } %>
</div>

<div class="table-wrap">
    <% if (responsables.isEmpty()) { %><div class="empty">Aucun responsable.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Matricule</th><th>Nom</th><th>E-mail</th><th>Téléphone</th><th>Centre</th><th>Nommé le</th><th></th></tr></thead>
        <tbody>
        <% for (Responsable r : responsables) { %>
        <tr>
            <td><%= Util.esc(r.getMatricule()) %></td>
            <td><%= Util.esc(r.getNomComplet()) %></td>
            <td><%= Util.esc(r.getEmail()) %></td>
            <td><%= Util.esc(r.getTelephone()) %></td>
            <td><%= Util.esc(r.getCentre().getNom()) %></td>
            <td><%= Util.date(r.getDateNomination()) %></td>
            <td class="actions">
                <a class="btn-sm ghost" href="<%= chemin %>/comptes?edit=<%= r.getId() %>&retourPage=responsables">Modifier</a>
                <form method="post" action="<%= chemin %>" onsubmit="return confirm('Supprimer ce responsable ?');">
                    <input type="hidden" name="action" value="supprimerResponsable">
                    <input type="hidden" name="id" value="<%= r.getId() %>">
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
