<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    Vector<Utilisateur> utilisateurs = (Vector<Utilisateur>) request.getAttribute("utilisateurs");
    Vector<Centre> centres = (Vector<Centre>) request.getAttribute("centres");
    Utilisateur edit = (Utilisateur) request.getAttribute("compteEdit");
    String retourPage = request.getParameter("retourPage") == null ? "comptes" : request.getParameter("retourPage");
    Centre centreEdit = null;
    String nomSaisi = (String) request.getAttribute("formNom");
    String prenomSaisi = (String) request.getAttribute("formPrenom");
    String emailSaisi = (String) request.getAttribute("formEmail");
    String telephoneSaisi = (String) request.getAttribute("formTelephone");
    String centreSaisi = (String) request.getAttribute("formCentreId");
    String typeSaisi = (String) request.getAttribute("formTypeCompte");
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
                    <option value="RESPONSABLE_CENTRE" <%= "EMPLOYEE".equals(typeSaisi) ? "" : "selected" %>>Responsable de centre</option>
                    <option value="EMPLOYEE" <%= "EMPLOYEE".equals(typeSaisi) ? "selected" : "" %>>Employé</option>
                </select></div>
            <div class="field"><label>Centre</label>
                <select name="centreId" required>
                    <% for (Centre c : centres) { %><option value="<%= c.getId() %>" <%= String.valueOf(c.getId()).equals(centreSaisi) ? "selected" : "" %>><%= ((c.getNom()) == null ? "" : String.valueOf((c.getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></option><% } %>
                </select></div>
            <div class="field"><label>Nom</label><input type="text" name="nom" required value="<%= nomSaisi == null ? "" : ((nomSaisi) == null ? "" : String.valueOf((nomSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Prénom</label><input type="text" name="prenom" required value="<%= prenomSaisi == null ? "" : ((prenomSaisi) == null ? "" : String.valueOf((prenomSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>E-mail</label><input type="email" name="email" required value="<%= emailSaisi == null ? "" : ((emailSaisi) == null ? "" : String.valueOf((emailSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Téléphone</label><input type="tel" name="telephone" required pattern="[0-9]{8}" maxlength="8" value="<%= telephoneSaisi == null ? "" : ((telephoneSaisi) == null ? "" : String.valueOf((telephoneSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Mot de passe (6 car. min.)</label><input type="password" name="mdp" required minlength="6"></div>
        </div>
        <p class="hint" style="margin:0 0 12px">Un centre n'a qu'un seul responsable ; il peut avoir plusieurs employés.</p>
        <button type="submit" class="btn-primary">Créer le compte</button>
    </form>
    <% } else { %>
    <h2>Modifier le compte de <%= ((edit.getNomComplet()) == null ? "" : String.valueOf((edit.getNomComplet())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %> <span class="muted" style="font-weight:400">(<%= ("SUPER_ADMIN".equals((edit.getRole())) ? "Super administrateur" : "RESPONSABLE_CENTRE".equals((edit.getRole())) ? "Responsable de centre" : "EMPLOYEE".equals((edit.getRole())) ? "Employé" : "Client") %>)</span></h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="modifierCompte">
        <input type="hidden" name="id" value="<%= edit.getId() %>">
        <input type="hidden" name="retourPage" value="<%= ((retourPage) == null ? "" : String.valueOf((retourPage)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>">
        <div class="form-grid">
            <div class="field"><label>Nom</label><input type="text" name="nom" required value="<%= nomSaisi == null ? ((edit.getNom()) == null ? "" : String.valueOf((edit.getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) : ((nomSaisi) == null ? "" : String.valueOf((nomSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Prénom</label><input type="text" name="prenom" required value="<%= prenomSaisi == null ? ((edit.getPrenom()) == null ? "" : String.valueOf((edit.getPrenom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) : ((prenomSaisi) == null ? "" : String.valueOf((prenomSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>E-mail</label><input type="email" name="email" required value="<%= emailSaisi == null ? ((edit.getEmail()) == null ? "" : String.valueOf((edit.getEmail())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) : ((emailSaisi) == null ? "" : String.valueOf((emailSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Téléphone</label><input type="tel" name="telephone" required pattern="[0-9]{8}" maxlength="8" value="<%= telephoneSaisi == null ? ((edit.getTelephone()) == null ? "" : String.valueOf((edit.getTelephone())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) : ((telephoneSaisi) == null ? "" : String.valueOf((telephoneSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <% if (centreEdit != null) { %>
            <div class="field"><label>Centre</label>
                <select name="centreId">
                    <% for (Centre c : centres) { %>
                    <option value="<%= c.getId() %>" <%= (centreSaisi == null ? c.getId() == centreEdit.getId() : String.valueOf(c.getId()).equals(centreSaisi)) ? "selected" : "" %>><%= ((c.getNom()) == null ? "" : String.valueOf((c.getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></option>
                    <% } %>
                </select></div>
            <% } %>
            <div class="field"><label>Nouveau mot de passe (vide = inchangé)</label><input type="password" name="mdp" minlength="6"></div>
        </div>
        <div class="form-actions">
            <button type="submit" class="btn-primary">Enregistrer</button>
            <a class="btn-sm ghost" href="<%= chemin %>/<%= ((retourPage) == null ? "" : String.valueOf((retourPage)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>">Annuler</a>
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
            <td><%= ((u.getNomComplet()) == null ? "" : String.valueOf((u.getNomComplet())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((u.getEmail()) == null ? "" : String.valueOf((u.getEmail())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ("SUPER_ADMIN".equals((u.getRole())) ? "Super administrateur" : "RESPONSABLE_CENTRE".equals((u.getRole())) ? "Responsable de centre" : "EMPLOYEE".equals((u.getRole())) ? "Employé" : "Client") %></td>
            <td><%= cu == null ? "<span class=\"muted\">-</span>" : ((cu.getNom()) == null ? "" : String.valueOf((cu.getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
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
