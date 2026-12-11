<%@ page contentType="text/html;charset=UTF-8" language="java" import="jee.project.miniprojectjee.models.*,java.util.*" %>
<%@ include file="/WEB-INF/jsp/_header.jsp" %>
<% Vector<Centre> centres = (Vector<Centre>) request.getAttribute("centres"); %>
<h1 class="page-title">Demander un travail</h1>
<p class="page-sub">Choisissez un centre, le type de travail et décrivez votre demande. Le prix unitaire sera fixé par l'employé lors de la validation de votre demande. Un nouveau travail n'est possible que si vos travaux précédents sont soldés.</p>

<form method="post" action="<%= chemin %>" class="panel">
    <input type="hidden" name="action" value="demanderTravail">
    <input type="hidden" name="retour" value="demande">

    <div class="type-switch">
        <label><input type="radio" name="type" value="SIMPLE" checked><span>Travail simple</span></label>
        <label><input type="radio" name="type" value="COMPOSITE"><span>Travail composite (plusieurs lignes)</span></label>
    </div>

    <div class="form-grid">
        <div class="field"><label>Centre</label>
            <select name="centreId" required>
                <option value="" disabled selected>Choisir un centre</option>
                <% for (Centre c : centres) { if (c.isActif()) { %>
                <option value="<%= c.getId() %>"><%= ((c.getNom()) == null ? "" : String.valueOf((c.getNom())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %> — <%= ((c.getVille()) == null ? "" : String.valueOf((c.getVille())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></option>
                <% } } %>
            </select></div>
        <div class="field"><label>Description</label><input type="text" name="description" placeholder="Ex : Photocopie de cours A4" required></div>
    </div>

    <!-- Travail simple -->
    <div id="blocSimple" class="form-grid">
        <div class="field"><label>Nombre de pages</label><input type="number" name="quantite" min="1" value="1" required></div>
    </div>

    <!-- Travail composite -->
    <div id="blocComposite" style="display:none">
        <h2 class="section-title" style="margin-top:6px">Lignes du travail</h2>
        <div id="lignes"></div>
        <button type="button" class="btn-sm ghost" id="btnAjouter">+ Ajouter une ligne</button>
        <p class="hint">Une ligne « Urgente » est traitée en priorité et son tarif est majoré de 50 % automatiquement.</p>
    </div>

    <div class="form-actions" style="margin-top:22px">
        <button type="submit" class="btn-primary">Envoyer la demande</button>
    </div>
</form>

<script>
    var blocSimple = document.getElementById('blocSimple');
    var blocComposite = document.getElementById('blocComposite');
    var conteneur = document.getElementById('lignes');

    function ajouterLigne() {
        var div = document.createElement('div');
        div.className = 'ligne-row sans-tarif';
        div.innerHTML =
            '<div class="field sm"><label>Description</label><input type="text" name="ligneDescription"></div>' +
            '<div class="field sm"><label>Quantité</label><input type="number" name="ligneQuantite" min="1" value="1"></div>' +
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