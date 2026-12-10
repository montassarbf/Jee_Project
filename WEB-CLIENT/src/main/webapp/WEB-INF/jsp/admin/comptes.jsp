<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    Vector<Utilisateur> utilisateurs = (Vector<Utilisateur>) request.getAttribute("utilisateurs");
    Vector<Centre> centres = (Vector<Centre>) request.getAttribute("centres");
    Utilisateur edit = (Utilisateur) request.getAttribute("compteEdit");
    String retourPage = request.getParameter("retourPage") == null ? "comptes" : request.getParameter("retourPage");
    Centre centreEdit = null;
    if (edit instanceof Responsable) {
        centreEdit = ((Responsable) edit).getCentre();
    } else if (edit instanceof Employe) {
        centreEdit = ((Employe) edit).getCentre();
    }
%>
<h1 class="page-title">Gestion des comptes</h1>
<p class="page-sub">Créez des comptes responsables et employés, modifiez les informations de n'importe quel compte, activez ou désactivez l'accès.</p>

<div class="panel">
    <% if (edit == null) { %>
    <h2>Nouveau compte</h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="creerCompte">
        <div class="form-grid">
            <div class="field"><label>Type de compte</label>
                <select name="typeCompte" required>
                    <option value="RESPONSABLE_CENTRE">Responsable de centre</option>
                    <option value="EMPLOYEE">Employé</option>
                </select></div>
            <div class="field"><label>Centre</label>
                <select name="centreId" required>
                    <% for (Centre c : centres) { %><option value="<%= c.getId() %>"><%= Util.esc(c.getNom()) %></option><% } %>
                </select></div>
            <div class="field"><label>Nom</label><input type="text" name="nom" required></div>
            <div class="field"><label>Prénom</label><input type="text" name="prenom" required></div>
            <div class="field"><label>E-mail</label><input type="email" name="email" required></div>
            <div class="field"><label>Téléphone</label><input type="text" name="telephone"></div>
            <div class="field"><label>Mot de passe (6 car. min.)</label><input type="password" name="mdp" required minlength="6"></div>
        </div>
        <p class="hint" style="margin:0 0 12px">Un centre n'a qu'un seul responsable ; il peut avoir plusieurs employés.</p>
        <button type="submit" class="btn-primary">Créer le compte</button>
    </form>
    <% } else { %>
    <h2>Modifier le compte de <%= Util.esc(edit.getNomComplet()) %> <span class="muted" style="font-weight:400">(<%= Util.roleLabel(edit.getRole()) %>)</span></h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="modifierCompte">
        <input type="hidden" name="id" value="<%= edit.getId() %>">
        <input type="hidden" name="retourPage" value="<%= Util.esc(retourPage) %>">
        <div class="form-grid">
            <div class="field"><label>Nom</label><input type="text" name="nom" required value="<%= Util.esc(edit.getNom()) %>"></div>
            <div class="field"><label>Prénom</label><input type="text" name="prenom" required value="<%= Util.esc(edit.getPrenom()) %>"></div>
            <div class="field"><label>E-mail</label><input type="email" name="email" required value="<%= Util.esc(edit.getEmail()) %>"></div>
            <div class="field"><label>Téléphone</label><input type="text" name="telephone" value="<%= Util.esc(edit.getTelephone()) %>"></div>
            <% if (centreEdit != null) { %>
            <div class="field"><label>Centre</label>
                <select name="centreId">
                    <% for (Centre c : centres) { %>
                    <option value="<%= c.getId() %>" <%= c.getId() == centreEdit.getId() ? "selected" : "" %>><%= Util.esc(c.getNom()) %></option>
                    <% } %>
                </select></div>
            <% } %>
            <div class="field"><label>Nouveau mot de passe (vide = inchangé)</label><input type="password" name="mdp" minlength="6"></div>
        </div>
        <div class="form-actions">
            <button type="submit" class="btn-primary">Enregistrer</button>
            <a class="btn-sm ghost" href="<%= chemin %>/<%= Util.esc(retourPage) %>">Annuler</a>
        </div>
    </form>
    <% } %>
</div>

<div class="table-wrap">
    <table class="table">
        <thead><tr><th>Nom</th><th>E-mail</th><th>Rôle</th><th>Centre</th><th>État</th><th></th></tr></thead>
        <tbody>
        <% for (Utilisateur u : utilisateurs) {
            Centre cu = null;
            if (u instanceof Responsable) { cu = ((Responsable) u).getCentre(); }
            if (u instanceof Employe) { cu = ((Employe) u).getCentre(); } %>
        <tr>
            <td><%= Util.esc(u.getNomComplet()) %></td>
            <td><%= Util.esc(u.getEmail()) %></td>
            <td><%= Util.roleLabel(u.getRole()) %></td>
            <td><%= cu == null ? "<span class=\"muted\">-</span>" : Util.esc(cu.getNom()) %></td>
            <td><span class="badge <%= u.isActif() ? "b-actif" : "b-inactif" %>"><%= u.isActif() ? "Actif" : "Désactivé" %></span></td>
            <td class="actions">
                <a class="btn-sm ghost" href="<%= chemin %>/comptes?edit=<%= u.getId() %>">Modifier</a>
                <% if (!u.getRole().equals("SUPER_ADMIN")) { %>
                <form method="post" action="<%= chemin %>">
                    <input type="hidden" name="action" value="changerEtat">
                    <input type="hidden" name="id" value="<%= u.getId() %>">
                    <button type="submit" class="btn-sm <%= u.isActif() ? "danger" : "cyan" %>"><%= u.isActif() ? "Désactiver" : "Activer" %></button>
                </form>
                <% } %>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
</div>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
