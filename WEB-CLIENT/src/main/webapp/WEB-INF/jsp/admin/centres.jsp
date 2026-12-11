<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<%
    Vector<Centre> centres = (Vector<Centre>) request.getAttribute("centres");
    Centre edit = (Centre) request.getAttribute("centreEdit");
    String nomSaisi = (String) request.getAttribute("formNom");
    String villeSaisie = (String) request.getAttribute("formVille");
    String adresseSaisie = (String) request.getAttribute("formAdresse");
    String telephoneSaisi = (String) request.getAttribute("formTelephone");
    Boolean actifSaisi = (Boolean) request.getAttribute("formActif");
%>
<h1 class="page-title">Gestion des centres</h1>
<p class="page-sub">Créer, modifier ou supprimer les centres de photocopie.</p>

<div class="panel">
    <% if (edit == null) { %>
    <h2>Nouveau centre</h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="creerCentre">
        <div class="form-grid">
            <div class="field"><label>Code (ex : SFX)</label><input type="text" name="code" required maxlength="6" value="<%= request.getAttribute("formCode") == null ? "" : (((String) request.getAttribute("formCode")) == null ? "" : String.valueOf(((String) request.getAttribute("formCode"))).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Nom</label><input type="text" name="nom" required value="<%= nomSaisi == null ? "" : ((nomSaisi) == null ? "" : String.valueOf((nomSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Ville</label><input type="text" name="ville" required value="<%= villeSaisie == null ? "" : ((villeSaisie) == null ? "" : String.valueOf((villeSaisie)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Adresse</label><input type="text" name="adresse" value="<%= adresseSaisie == null ? "" : ((adresseSaisie) == null ? "" : String.valueOf((adresseSaisie)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Téléphone</label><input type="tel" name="telephone" required pattern="[0-9]{8}" maxlength="8" value="<%= telephoneSaisi == null ? "" : ((telephoneSaisi) == null ? "" : String.valueOf((telephoneSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
        </div>
        <button type="submit" class="btn-primary">Créer le centre</button>
    </form>
    <% } else { %>
    <h2>Modifier le centre <%= ((edit.getCode()) == null ? "" : String.valueOf((edit.getCode())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></h2>
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="modifierCentre">
        <input type="hidden" name="id" value="<%= edit.getId() %>">
        <div class="form-grid">
            <div class="field"><label>Nom</label><input type="text" name="nom" required value="<%= nomSaisi == null ? ((edit.getNom()) == null ? "" : String.valueOf((edit.getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) : ((nomSaisi) == null ? "" : String.valueOf((nomSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Ville</label><input type="text" name="ville" required value="<%= villeSaisie == null ? ((edit.getVille()) == null ? "" : String.valueOf((edit.getVille())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) : ((villeSaisie) == null ? "" : String.valueOf((villeSaisie)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Adresse</label><input type="text" name="adresse" value="<%= adresseSaisie == null ? ((edit.getAdresse()) == null ? "" : String.valueOf((edit.getAdresse())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) : ((adresseSaisie) == null ? "" : String.valueOf((adresseSaisie)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label>Téléphone</label><input type="tel" name="telephone" required pattern="[0-9]{8}" maxlength="8" value="<%= telephoneSaisi == null ? ((edit.getTelephone()) == null ? "" : String.valueOf((edit.getTelephone())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) : ((telephoneSaisi) == null ? "" : String.valueOf((telephoneSaisi)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
            <div class="field"><label><input type="checkbox" name="actif" style="width:auto;height:auto" <%= (actifSaisi == null ? edit.isActif() : actifSaisi.booleanValue()) ? "checked" : "" %>> Centre actif</label></div>
        </div>
        <div class="form-actions">
            <button type="submit" class="btn-primary">Enregistrer</button>
            <a class="btn-sm ghost" href="<%= chemin %>/centres">Annuler</a>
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
            <td><strong><%= ((c.getCode()) == null ? "" : String.valueOf((c.getCode())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></strong></td>
            <td><%= ((c.getNom()) == null ? "" : String.valueOf((c.getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((c.getVille()) == null ? "" : String.valueOf((c.getVille())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((c.getAdresse()) == null ? "" : String.valueOf((c.getAdresse())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><%= ((c.getTelephone()) == null ? "" : String.valueOf((c.getTelephone())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></td>
            <td><span class="badge <%= c.isActif() ? "b-actif" : "b-inactif" %>"><%= c.isActif() ? "Actif" : "Fermé" %></span></td>
            <td class="actions">
                <a class="btn-sm ghost" href="<%= chemin %>/centres?edit=<%= c.getId() %>">Modifier</a>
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
