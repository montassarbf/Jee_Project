<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,jee.project.miniprojectjee.web.Util,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% Vector<Client> clients = (Vector<Client>) request.getAttribute("clients"); %>
<h1 class="page-title">Enregistrer un travail</h1>
<p class="page-sub">Un client ayant un travail non soldé ne peut pas recevoir un nouveau travail.</p>

<form method="post" action="<%= chemin %>" class="panel" id="formTravail">
    <input type="hidden" name="action" value="creerTravail">
    <input type="hidden" name="retour" value="nouveau">

    <div class="type-switch">
        <label><input type="radio" name="type" value="SIMPLE" checked><span>Travail simple</span></label>
        <label><input type="radio" name="type" value="COMPOSITE"><span>Travail composite (plusieurs lignes)</span></label>
    </div>

    <div class="form-grid">
        <div class="field"><label>Client</label>
            <select name="clientId" required>
                <option value="" disabled selected>Choisir un client</option>
                <% for (Client c : clients) { %>
                <option value="<%= c.getId() %>"><%= Util.esc(c.getNomComplet()) %> — <%= Util.esc(c.getEmail()) %></option>
                <% } %>
            </select></div>
        <div class="field"><label>Description générale</label><input type="text" name="description" required></div>
    </div>

    <!-- Travail simple -->
    <div id="blocSimple" class="form-grid">
        <div class="field"><label>Quantité (pages)</label><input type="number" name="quantite" min="1" value="1" required></div>
        <div class="field"><label>Tarif unitaire (DT)</label><input type="text" name="tarif" value="0.100" required></div>
    </div>

    <!-- Travail composite -->
    <div id="blocComposite" style="display:none">
        <h2 class="section-title" style="margin-top:6px">Lignes du travail</h2>
        <div id="lignes"></div>
        <button type="button" class="btn-sm ghost" id="btnAjouter">+ Ajouter une ligne</button>
        <p class="hint">Une ligne « Urgente » est traitée en priorité et son tarif est majoré de 50 % automatiquement.</p>
    </div>

    <div class="form-actions" style="margin-top:22px">
        <button type="submit" class="btn-primary">Enregistrer le travail</button>
        <a class="btn-sm ghost" href="<%= chemin %>?page=travaux">Annuler</a>
    </div>
</form>

<script>
    var blocSimple = document.getElementById('blocSimple');
    var blocComposite = document.getElementById('blocComposite');
    var conteneur = document.getElementById('lignes');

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
        div.querySelector('button').addEventListener('click', function () {
            if (conteneur.children.length > 1) { conteneur.removeChild(div); }
        });
        conteneur.appendChild(div);
    }

    // affiche le bloc correspondant au type choisi (les champs masqués sont désactivés)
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
    ajouterLigne();
    changerType();
</script>
<%@ include file="/WEB-INF/jsp/_footer.jsp" %>
