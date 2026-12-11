<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String error = request.getAttribute("error") == null ? null : request.getAttribute("error").toString();
    String fullName = request.getAttribute("fullName") == null ? "" : request.getAttribute("fullName").toString();
    String email = request.getAttribute("email") == null ? "" : request.getAttribute("email").toString();
    String telephone = request.getAttribute("telephone") == null ? "" : request.getAttribute("telephone").toString();
    if (error != null) {
        error = error.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
    fullName = fullName.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&#39;");
    email = email.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&#39;");
    telephone = telephone.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&#39;");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Inscription | Centre de photocopie</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/auth.css">
</head>
<body>
    <span class="deco tri t1"></span>
    <span class="deco tri t2"></span>
    <span class="deco circle c1"></span>
    <span class="deco circle c2"></span>
    <span class="deco circle c3"></span>
    <span class="deco dots d1"></span>
    <span class="deco dots d2"></span>

    <main class="auth-card">
        <header class="topbar">
            <a class="brand" href="<%= request.getContextPath() %>/login">
                <img src="<%= request.getContextPath() %>/images/logo.png" alt="logo" class="logo"/>
            </a>
            <a class="btn-outline" href="<%= request.getContextPath() %>/login">Se connecter</a>
        </header>

        <section class="content">
            <div class="form-wrap">
                <h1>Créez votre compte client</h1>

                <% if (error != null) { %>
                    <div class="alert" role="alert"><%= error %></div>
                <% } %>
                <div class="alert" id="clientError" role="alert" hidden></div>

                <form action="<%= request.getContextPath() %>/register" method="post" id="registerForm">
                    <div class="field">
                        <input type="text" name="fullName" placeholder="Nom complet" required autocomplete="name" value="<%= fullName %>">
                    </div>

                    <div class="field">
                        <input type="email" name="email" placeholder="Votre email" required autocomplete="email" value="<%= email %>">
                    </div>

                    <div class="field">
                        <input type="tel" name="telephone" placeholder="Téléphone (8 chiffres)" required pattern="[0-9]{8}" maxlength="8" autocomplete="tel" value="<%= telephone %>">
                    </div>

                    <div class="field">
                        <input type="password" name="password" id="password" placeholder="Mot de passe" required minlength="6" autocomplete="new-password">
                        <button type="button" class="toggle-pw" data-target="password" aria-label="Afficher le mot de passe">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                        </button>
                    </div>

                    <div class="field">
                        <input type="password" name="confirmPassword" id="confirmPassword" placeholder="Confirmer le mot de passe" required autocomplete="new-password">
                        <button type="button" class="toggle-pw" data-target="confirmPassword" aria-label="Afficher la confirmation">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                        </button>
                    </div>

                    <div class="row">
                        <a href="<%= request.getContextPath() %>/login">Déjà inscrit ?</a>
                        <button type="submit" class="btn-primary">S'inscrire</button>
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

        document.getElementById('registerForm').addEventListener('submit', function (e) {
            var pw = document.getElementById('password').value;
            var confirm = document.getElementById('confirmPassword').value;
            var box = document.getElementById('clientError');
            if (pw !== confirm) {
                e.preventDefault();
                box.textContent = 'Les mots de passe ne correspondent pas.';
                box.hidden = false;
            } else {
                box.hidden = true;
            }
        });
    </script>
</body>
</html>
