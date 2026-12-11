<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    Vector<Responsable> responsables = (Vector<Responsable>) request.getAttribute("responsables");
    Vector<Centre> centres = (Vector<Centre>) request.getAttribute("centres");
    Vector<Centre> centresAvecResponsable = new Vector<Centre>();
    for (Responsable responsable : responsables) {
        centresAvecResponsable.add(responsable.getCentre());
    }
    Vector<Centre> libres = new Vector<Centre>();
    String nomSaisi = (String) request.getAttribute("formNom");
    String prenomSaisi = (String) request.getAttribute("formPrenom");
    String emailSaisi = (String) request.getAttribute("formEmail");
    String telephoneSaisi = (String) request.getAttribute("formTelephone");
    String centreSaisi = (String) request.getAttribute("formCentreId");
    for (Centre c : centres) {
        if (!centresAvecResponsable.contains(c)) {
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
                    <% if (centreSaisi != null) {
                        for (Centre c : centres) {
                            if (String.valueOf(c.getId()).equals(centreSaisi) && !libres.contains(c)) { %>
                    <option value="<%= c.getId() %>" selected><%= ((c.getNom()) == null ? "" : String.valueOf((c.getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %> (responsable déjà attribué)</option>
                    <%      }
                        }
                    } %>
                    <% for (Centre c : libres) { %><option value="<%= c.getId() %>" <%= String.valueOf(c.getId()).equals(centreSaisi) ? "selected" : "" %>><%= ((c.getNom()) == null ? "" : String.valueOf((c.getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></option><% } %>
                </select></div>
            <div class="field"><label>Nom</label><input type="text" name="nom" required value="<%= nomSaisi == null ? "" : ((nomSaisi) == null ? "" : String.valueOf((nomSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Prénom</label><input type="text" name="prenom" required value="<%= prenomSaisi == null ? "" : ((prenomSaisi) == null ? "" : String.valueOf((prenomSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>E-mail</label><input type="email" name="email" required value="<%= emailSaisi == null ? "" : ((emailSaisi) == null ? "" : String.valueOf((emailSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Téléphone</label><input type="tel" name="telephone" required pattern="[0-9]{8}" maxlength="8" value="<%= telephoneSaisi == null ? "" : ((telephoneSaisi) == null ? "" : String.valueOf((telephoneSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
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
            <td><%= ((r.getMatricule()) == null ? "" : String.valueOf((r.getMatricule())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((r.getNomComplet()) == null ? "" : String.valueOf((r.getNomComplet())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((r.getEmail()) == null ? "" : String.valueOf((r.getEmail())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((r.getTelephone()) == null ? "" : String.valueOf((r.getTelephone())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((r.getCentre().getNom()) == null ? "" : String.valueOf((r.getCentre().getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((r.getDateNomination()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((r.getDateNomination()))) %></td>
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
