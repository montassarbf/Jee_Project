<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/jsp/_header.jsp" %>
<%!
    private String echapperHtml(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private String valeurLigne(String[] valeurs, int index, String valeurParDefaut) {
        return valeurs == null || index >= valeurs.length || valeurs[index] == null
                ? valeurParDefaut : valeurs[index];
    }
%>
<%
    Vector<Client> clients = (Vector<Client>) request.getAttribute("clients");
    String formNom = (String) request.getAttribute("formNom");
    String formPrenom = (String) request.getAttribute("formPrenom");
    String formEmail = (String) request.getAttribute("formEmail");
    String formTelephone = (String) request.getAttribute("formTelephone");
    String erreurFormulaire = (String) request.getAttribute("erreurFormulaire");
    String clientChoisi = (String) request.getAttribute("clientIdSaisi");
    if (clientChoisi == null) {
        clientChoisi = request.getParameter("clientId");
    }
    String typeSaisi = (String) request.getAttribute("typeSaisi");
    if (!"COMPOSITE".equals(typeSaisi)) {
        typeSaisi = "SIMPLE";
    }
    String descriptionSaisie = (String) request.getAttribute("descriptionSaisie");
    String quantiteSaisie = (String) request.getAttribute("quantiteSaisie");
    String tarifSaisi = (String) request.getAttribute("tarifSaisi");
    String prepaiementSaisi = (String) request.getAttribute("prepaiementSaisi");
    String modePrepaiementSaisi = (String) request.getAttribute("modePrepaiementSaisi");
    String[] ligneDescriptions = (String[]) request.getAttribute("ligneDescriptionsSaisies");
    String[] ligneQuantites = (String[]) request.getAttribute("ligneQuantitesSaisies");
    String[] ligneTarifs = (String[]) request.getAttribute("ligneTarifsSaisis");
    String[] lignePriorites = (String[]) request.getAttribute("lignePrioritesSaisies");
    int nombreLignes = 0;
    if (ligneDescriptions != null) nombreLignes = Math.max(nombreLignes, ligneDescriptions.length);
    if (ligneQuantites != null) nombreLignes = Math.max(nombreLignes, ligneQuantites.length);
    if (ligneTarifs != null) nombreLignes = Math.max(nombreLignes, ligneTarifs.length);
    if (lignePriorites != null) nombreLignes = Math.max(nombreLignes, lignePriorites.length);
%>
<h1 class="page-title">Enregistrer un travail</h1>
<p class="page-sub">Un client ayant un travail non soldé ne peut pas recevoir un nouveau travail.</p>
<% if (erreurFormulaire != null) { %>
<div class="alert" role="alert"><%= echapperHtml(erreurFormulaire) %></div>
<% } %>

<form method="post" action="<%= chemin %>" class="panel" id="formTravail">
    <input type="hidden" name="action" value="creerTravail">
    <input type="hidden" name="retour" value="nouveau">

    <div class="type-switch">
        <label><input type="radio" name="type" value="SIMPLE" <%= "SIMPLE".equals(typeSaisi) ? "checked" : "" %>><span>Travail simple</span></label>
        <label><input type="radio" name="type" value="COMPOSITE" <%= "COMPOSITE".equals(typeSaisi) ? "checked" : "" %>><span>Travail composite (plusieurs lignes)</span></label>
    </div>

    <div class="form-grid">
        <div class="field"><label>Client</label>
            <div class="client-row">
                <select name="clientId" required>
                    <option value="" disabled <%= clientChoisi == null || clientChoisi.isEmpty() ? "selected" : "" %>>Choisir un client</option>
                    <% for (Client c : clients) { %>
                    <option value="<%= c.getId() %>" <%= String.valueOf(c.getId()).equals(clientChoisi) ? "selected" : "" %>><%= ((c.getNomComplet()) == null ? "" : String.valueOf((c.getNomComplet())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %> — <%= ((c.getEmail()) == null ? "" : String.valueOf((c.getEmail())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></option>
                    <% } %>
                </select>
                <button type="button" class="btn-sm btn-plus" id="btnNouveauClient" title="Ajouter un nouveau client">+</button>
            </div></div>
        <div class="field"><label>Description générale</label><input type="text" name="description" required value="<%= echapperHtml(descriptionSaisie) %>"></div>
    </div>

    <div id="blocSimple" class="form-grid">
        <div class="field"><label>Quantité (pages)</label><input type="number" name="quantite" min="1" value="<%= echapperHtml(quantiteSaisie == null ? "1" : quantiteSaisie) %>" required></div>
        <div class="field"><label>Tarif unitaire (DT)</label><input type="text" name="tarif" value="<%= echapperHtml(tarifSaisi == null ? "0.100" : tarifSaisi) %>" required></div>
    </div>

    <div id="blocComposite" style="display:none">
        <h2 class="section-title" style="margin-top:6px">Lignes du travail</h2>
        <div id="lignes">
            <% for (int i = 0; i < nombreLignes; i++) {
                String ligneDescription = valeurLigne(ligneDescriptions, i, "");
                String ligneQuantite = valeurLigne(ligneQuantites, i, "1");
                String ligneTarif = valeurLigne(ligneTarifs, i, "0.100");
                String lignePriorite = valeurLigne(lignePriorites, i, "NORMALE");
            %>
            <div class="ligne-row">
                <div class="field sm"><label>Description</label><input type="text" name="ligneDescription" value="<%= echapperHtml(ligneDescription) %>"></div>
                <div class="field sm"><label>Quantité</label><input type="number" name="ligneQuantite" min="1" value="<%= echapperHtml(ligneQuantite) %>"></div>
                <div class="field sm"><label>Tarif unitaire (DT)</label><input type="text" name="ligneTarif" value="<%= echapperHtml(ligneTarif) %>"></div>
                <div class="field sm"><label>Priorité</label><select name="lignePriorite">
                    <% if (!"NORMALE".equals(lignePriorite) && !"URGENTE".equals(lignePriorite)) { %>
                    <option value="<%= echapperHtml(lignePriorite) %>" selected><%= echapperHtml(lignePriorite) %></option>
                    <% } %>
                    <option value="NORMALE" <%= "NORMALE".equals(lignePriorite) ? "selected" : "" %>>Normale</option>
                    <option value="URGENTE" <%= "URGENTE".equals(lignePriorite) ? "selected" : "" %>>Urgente</option>
                </select></div>
                <button type="button" class="btn-sm danger">Retirer</button>
            </div>
            <% } %>
        </div>
        <button type="button" class="btn-sm ghost" id="btnAjouter">+ Ajouter une ligne</button>
        <p class="hint">Une ligne « Urgente » est traitée en priorité et son tarif est majoré de 50 % automatiquement.</p>
    </div>

    <h2 class="section-title">Prépaiement <span class="muted" style="font-weight:400">(facultatif)</span></h2>
    <p class="hint">Le prépaiement ne peut pas dépasser 50 % du montant total du travail.</p>
    <div class="form-grid">
        <div class="field"><label>Montant versé maintenant (DT)</label><input type="text" name="prepaiement" placeholder="Laisser vide si aucun prépaiement" value="<%= echapperHtml(prepaiementSaisi) %>"></div>
        <div class="field"><label>Mode de paiement</label>
            <select name="modePrepaiement">
                <% for (ModePaiement m : ModePaiement.values()) { %><option value="<%= m.name() %>" <%= m.name().equals(modePrepaiementSaisi) ? "selected" : "" %>><%= m.getLabel() %></option><% } %>
            </select></div>
    </div>

    <div class="form-actions" style="margin-top:22px">
        <button type="submit" class="btn-primary">Enregistrer le travail</button>
        <a class="btn-sm ghost" href="<%= chemin %>/travaux">Annuler</a>
    </div>
</form>

<dialog id="dialogClient" class="dialog-client">
    <form method="post" action="<%= chemin %>">
        <input type="hidden" name="action" value="creerClient">
        <h2 class="section-title" style="margin-top:0">Nouveau client</h2>
        <div class="field"><label>Nom</label><input type="text" name="nom" required value="<%= formNom == null ? "" : ((formNom) == null ? "" : String.valueOf((formNom)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
        <div class="field"><label>Prénom</label><input type="text" name="prenom" required value="<%= formPrenom == null ? "" : ((formPrenom) == null ? "" : String.valueOf((formPrenom)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
        <div class="field"><label>E-mail</label><input type="email" name="email" required value="<%= formEmail == null ? "" : ((formEmail) == null ? "" : String.valueOf((formEmail)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
        <div class="field"><label>Téléphone</label><input type="tel" name="telephone" required pattern="[0-9]{8}" maxlength="8" value="<%= formTelephone == null ? "" : ((formTelephone) == null ? "" : String.valueOf((formTelephone)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %>"></div>
        <div class="field"><label>Mot de passe provisoire (6 caractères minimum)</label><input type="text" name="mdp" minlength="6" required></div>
        <div class="form-actions">
            <button type="submit" class="btn-primary">Créer le client</button>
            <button type="button" class="btn-sm ghost" id="btnFermerClient">Annuler</button>
        </div>
    </form>
</dialog>

<script>
    var blocSimple = document.getElementById('blocSimple');
    var blocComposite = document.getElementById('blocComposite');
    var conteneur = document.getElementById('lignes');

    function activerSuppressionLigne(div) {
        div.querySelector('button').addEventListener('click', function () {
            if (conteneur.children.length > 1) { conteneur.removeChild(div); }
        });
    }

    function ajouterLigne() {
        var div = document.createElement('div');
        div.className = 'ligne-row';
        div.innerHTML =
            '<div class="field sm"><label>Description</label><input type="text" name="ligneDescription"></div>' +
            '<div class="field sm"><label>Quantité</label><input type="number" name="ligneQuantite" min="1" value="1"></div>' +
            '<div class="field sm"><label>Tarif unitaire (DT)</label><input type="text" name="ligneTarif" value="0.100"></div>' +
            '<div class="field sm"><label>Priorité</label><select name="lignePriorite">' +
            '<option value="NORMALE">Normale</option><option value="URGENTE">Urgente</option></select></div>' +
            '<button type="button" class="btn-sm danger">Retirer</button>';
        activerSuppressionLigne(div);
        conteneur.appendChild(div);
    }

    function changerType() {
        var composite = document.querySelector('input[name=type]:checked').value === 'COMPOSITE';
        blocSimple.style.display = composite ? 'none' : '';
        blocComposite.style.display = composite ? '' : 'none';
        blocSimple.querySelectorAll('input').forEach(function (i) { i.disabled = composite; });
        blocComposite.querySelectorAll('input,select').forEach(function (i) { i.disabled = !composite; });
    }

    document.getElementById('btnAjouter').addEventListener('click', function () {
        ajouterLigne();
        changerType();
    });
    document.querySelectorAll('input[name=type]').forEach(function (r) { r.addEventListener('change', changerType); });
    conteneur.querySelectorAll('.ligne-row').forEach(activerSuppressionLigne);
    if (conteneur.children.length === 0) { ajouterLigne(); }
    changerType();

    var dialogClient = document.getElementById('dialogClient');
    document.getElementById('btnNouveauClient').addEventListener('click', function () {
        dialogClient.showModal();
    });
    document.getElementById('btnFermerClient').addEventListener('click', function () {
        dialogClient.close();
    });
    if (<%= request.getAttribute("error") != null ? "true" : "false" %>) {
        dialogClient.showModal();
    }
</script>
<%@ include file="/jsp/_footer.jsp" %>
