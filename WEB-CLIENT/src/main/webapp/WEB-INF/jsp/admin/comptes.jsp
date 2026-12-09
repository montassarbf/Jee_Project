<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% Vector<Utilisateur> utilisateurs = (Vector<Utilisateur>) request.getAttribute("utilisateurs"); %>
<h1 class="page-title">Gestion des comptes</h1>
<p class="page-sub">Activez ou désactivez l'accès des utilisateurs au système.</p>

<div class="table-wrap">
    <table class="table">
        <thead><tr><th>Nom</th><th>E-mail</th><th>Rôle</th><th>État</th><th></th></tr></thead>
        <tbody>
        <% for (Utilisateur u : utilisateurs) { %>
        <tr>
            <td><%= Util.esc(u.getNomComplet()) %></td>
            <td><%= Util.esc(u.getEmail()) %></td>
            <td><%= Util.roleLabel(u.getRole()) %></td>
            <td><span class="badge <%= u.isActif() ? "b-actif" : "b-inactif" %>"><%= u.isActif() ? "Actif" : "Désactivé" %></span></td>
            <td>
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
