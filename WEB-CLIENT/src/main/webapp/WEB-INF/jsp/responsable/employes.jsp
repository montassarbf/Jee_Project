<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% Vector<Employe> employes = (Vector<Employe>) request.getAttribute("employes"); %>
<h1 class="page-title">Employés du centre</h1>
<p class="page-sub">Ajoutez ou retirez les employés qui enregistrent les travaux et les paiements.</p>

<div class="panel">
    <h2>Nouvel employé</h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="creerEmploye">
        <input type="hidden" name="retour" value="employes">
        <div class="form-grid">
            <div class="field"><label>Nom</label><input type="text" name="nom" required></div>
            <div class="field"><label>Prénom</label><input type="text" name="prenom" required></div>
            <div class="field"><label>E-mail</label><input type="email" name="email" required></div>
            <div class="field"><label>Téléphone</label><input type="text" name="telephone"></div>
            <div class="field"><label>Mot de passe (6 car. min.)</label><input type="password" name="mdp" required minlength="6"></div>
        </div>
        <button type="submit" class="btn-primary">Ajouter l'employé</button>
    </form>
</div>

<div class="table-wrap">
    <% if (employes.isEmpty()) { %><div class="empty">Aucun employé dans ce centre.</div><% } else { %>
    <table class="table">
        <thead><tr><th>Matricule</th><th>Nom</th><th>E-mail</th><th>Téléphone</th><th>Embauché le</th><th></th></tr></thead>
        <tbody>
        <% for (Employe e : employes) { %>
        <tr>
            <td><%= Util.esc(e.getMatricule()) %></td>
            <td><%= Util.esc(e.getNomComplet()) %></td>
            <td><%= Util.esc(e.getEmail()) %></td>
            <td><%= Util.esc(e.getTelephone()) %></td>
            <td><%= Util.date(e.getDateEmbauche()) %></td>
            <td>
                <form method="post" action="<%= chemin %>" onsubmit="return confirm('Supprimer cet employé ?');">
                    <input type="hidden" name="action" value="supprimerEmploye">
                    <input type="hidden" name="id" value="<%= e.getId() %>">
                    <input type="hidden" name="retour" value="employes">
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
