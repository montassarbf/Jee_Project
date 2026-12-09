<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% Vector<Centre> centres = (Vector<Centre>) request.getAttribute("centres"); %>
<h1 class="page-title">Demander un travail</h1>
<p class="page-sub">Choisissez un centre et décrivez votre travail. Tarif standard : 0,100 DT par page. Un nouveau travail n'est possible que si vos travaux précédents sont soldés.</p>

<form method="post" action="<%= chemin %>" class="panel">
    <input type="hidden" name="action" value="demanderTravail">
    <input type="hidden" name="retour" value="demande">
    <div class="form-grid">
        <div class="field"><label>Centre</label>
            <select name="centreId" required>
                <option value="" disabled selected>Choisir un centre</option>
                <% for (Centre c : centres) { if (c.isActif()) { %>
                <option value="<%= c.getId() %>"><%= Util.esc(c.getNom()) %> — <%= Util.esc(c.getVille()) %></option>
                <% } } %>
            </select></div>
        <div class="field"><label>Description</label><input type="text" name="description" placeholder="Ex : Photocopie de cours A4" required></div>
        <div class="field"><label>Nombre de pages</label><input type="number" name="quantite" min="1" value="1" required></div>
    </div>
    <button type="submit" class="btn-primary">Envoyer la demande</button>
</form>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
