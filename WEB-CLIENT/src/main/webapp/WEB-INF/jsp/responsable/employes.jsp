<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    Vector<Employe> employes = (Vector<Employe>) request.getAttribute("employes");
    String nomSaisi = (String) request.getAttribute("formNom");
    String prenomSaisi = (String) request.getAttribute("formPrenom");
    String emailSaisi = (String) request.getAttribute("formEmail");
    String telephoneSaisi = (String) request.getAttribute("formTelephone");
%>
<h1 class="page-title">Employés du centre</h1>
<p class="page-sub">Ajoutez ou retirez les employés qui enregistrent les travaux et les paiements.</p>

<div class="panel">
    <h2>Nouvel employé</h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="creerEmploye">
        <input type="hidden" name="retour" value="employes">
        <div class="form-grid">
            <div class="field"><label>Nom</label><input type="text" name="nom" required value="<%= nomSaisi == null ? "" : ((nomSaisi) == null ? "" : String.valueOf((nomSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Prénom</label><input type="text" name="prenom" required value="<%= prenomSaisi == null ? "" : ((prenomSaisi) == null ? "" : String.valueOf((prenomSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>E-mail</label><input type="email" name="email" required value="<%= emailSaisi == null ? "" : ((emailSaisi) == null ? "" : String.valueOf((emailSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Téléphone</label><input type="tel" name="telephone" required pattern="[0-9]{8}" maxlength="8" value="<%= telephoneSaisi == null ? "" : ((telephoneSaisi) == null ? "" : String.valueOf((telephoneSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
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
            <td><%= ((e.getMatricule()) == null ? "" : String.valueOf((e.getMatricule())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((e.getNomComplet()) == null ? "" : String.valueOf((e.getNomComplet())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((e.getEmail()) == null ? "" : String.valueOf((e.getEmail())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((e.getTelephone()) == null ? "" : String.valueOf((e.getTelephone())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((e.getDateEmbauche()) == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format((e.getDateEmbauche()))) %></td>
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
