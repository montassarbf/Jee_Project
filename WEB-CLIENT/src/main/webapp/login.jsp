<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // messages envoyés par les servlets (affichés une seule fois, l'URL reste /login.jsp)
    String error = (String) session.getAttribute("error");
    String success = (String) session.getAttribute("success");
    session.removeAttribute("error");
    session.removeAttribute("success");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Connexion | Centre de photocopie</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/auth.css">
</head>
<body>
<!-- background decorations -->
<span class="deco tri t1"></span>
<span class="deco tri t2"></span>
<span class="deco circle c1"></span>
<span class="deco circle c2"></span>
<span class="deco circle c3"></span>
<span class="deco dots d1"></span>
<span class="deco dots d2"></span>

<main class="auth-card">
    <header class="topbar">
        <a class="brand" href="<%= request.getContextPath() %>/login.jsp">
            <img src="<%= request.getContextPath() %>/images/logo.png" alt="logo" class="logo"/>
        </a>
        <a class="btn-outline" href="<%= request.getContextPath() %>/register.jsp">S'inscrire</a>
    </header>

    <section class="content">
        <div class="form-wrap">
            <h1>Connectez-vous à votre compte</h1>

            <% if (error != null) { %>
            <div class="alert" role="alert"><%= error %></div>
            <% } %>
            <% if (success != null) { %>
            <div class="alert ok" role="status"><%= success %></div>
            <% } %>

            <form action="<%= request.getContextPath() %>/login" method="post">
                <div class="field">
                    <input type="email" name="email" placeholder="Votre email" required autocomplete="email">
                </div>

                <div class="field">
                    <input type="password" name="password" id="password" placeholder="Mot de passe" required autocomplete="current-password">
                    <button type="button" class="toggle-pw" data-target="password" aria-label="Afficher le mot de passe">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                    </button>
                </div>

                <div class="field">
                    <select name="role" required aria-label="Votre rôle">
                        <option value="" disabled selected>Choisir votre rôle</option>
                        <option value="CLIENT">Client</option>
                        <option value="EMPLOYEE">Employé</option>
                        <option value="RESPONSABLE_CENTRE">Responsable du centre</option>
                        <option value="SUPER_ADMIN">Super administrateur</option>
                    </select>
                </div>

                <div class="row">
                    <a href="#">Mot de passe oublié ?</a>
                    <button type="submit" class="btn-primary">Se connecter</button>
                </div>
            </form>
        </div>

        <div class="illustration">
            <img src="<%= request.getContextPath() %>/images/illustration.png" alt="Employé portant une pile de documents devant une photocopieuse">
        </div>
    </section>

    <footer class="footer">
        <span>© Centre de photocopie 2026</span>
        <a href="#">Conditions</a>
        <a href="#">Confidentialité</a>
        <a href="#">Aide</a>
    </footer>
</main>

<script>
    document.querySelectorAll('.toggle-pw').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var input = document.getElementById(btn.dataset.target);
            input.type = input.type === 'password' ? 'text' : 'password';
        });
    });
</script>
</body>
</html>
