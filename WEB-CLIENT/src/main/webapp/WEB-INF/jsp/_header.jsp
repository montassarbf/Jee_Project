<%@ page pageEncoding="UTF-8" %>
<%
    // Variables communes à toutes les pages du tableau de bord
    Utilisateur user = (Utilisateur) request.getAttribute("user");
    String chemin = (String) request.getAttribute("chemin");
    String pageActive = (String) request.getAttribute("page");
    String ctx = request.getContextPath();
    Travail travail = (Travail) request.getAttribute("travail");

    String[][] menu;
    String role = user.getRole();
    if (role.equals("SUPER_ADMIN")) {
        menu = new String[][] { {"centres", "Centres"}, {"responsables", "Responsables"},
                {"comptes", "Comptes"}, {"rapports", "Rapports"} };
    } else if (role.equals("RESPONSABLE_CENTRE")) {
        menu = new String[][] { {"travaux", "Travaux"}, {"employes", "Employés"},
                {"caisse", "Caisse journalière"} };
    } else if (role.equals("EMPLOYEE")) {
        menu = new String[][] { {"travaux", "Travaux"}, {"nouveau", "Nouveau travail"} };
    } else {
        menu = new String[][] { {"travaux", "Mes travaux"}, {"demande", "Demander un travail"},
                {"fidelite", "Fidélité"} };
    }

    // messages affichés une seule fois (envoyés par les servlets après une action)
    String flashError = (String) session.getAttribute("flashError");
    String flashSuccess = (String) session.getAttribute("flashSuccess");
    String requestError = (String) request.getAttribute("error");
    session.removeAttribute("flashError");
    session.removeAttribute("flashSuccess");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Centre de photocopie</title>
    <link rel="stylesheet" href="<%= ctx %>/css/auth.css">
    <link rel="stylesheet" href="<%= ctx %>/css/app.css">
</head>
<body class="app">
<span class="deco tri t1"></span>
<span class="deco circle c1"></span>
<span class="deco circle c2"></span>
<span class="deco dots d1"></span>

<main class="app-card">
    <header class="topbar app-topbar">
        <a class="brand" href="<%= chemin %>">
            <img src="<%= ctx %>/images/logo.png" alt="logo" class="logo"/>
        </a>
        <nav class="nav">
            <% for (String[] item : menu) { %>
            <a href="<%= chemin %>/<%= item[0] %>"
               class="<%= item[0].equals(pageActive) ? "active" : "" %>"><%= item[1] %></a>
            <% } %>
        </nav>
        <div class="userbox">
            <div class="who"><%= ((user.getNomComplet()) == null ? "" : String.valueOf((user.getNomComplet())).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %><small><%= ("SUPER_ADMIN".equals((role)) ? "Super administrateur" : "RESPONSABLE_CENTRE".equals((role)) ? "Responsable de centre" : "EMPLOYEE".equals((role)) ? "Employé" : "Client") %></small></div>
            <a class="btn-outline" href="<%= ctx %>/logout">Déconnexion</a>
        </div>
    </header>

    <section class="app-content">
        <% if (flashError != null || flashSuccess != null || requestError != null) { %>
        <div class="alert-wrap">
            <% if (flashError != null) { %><div class="alert" role="alert"><%= ((flashError) == null ? "" : String.valueOf((flashError)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></div><% } %>
            <% if (flashSuccess != null) { %><div class="alert ok" role="status"><%= ((flashSuccess) == null ? "" : String.valueOf((flashSuccess)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></div><% } %>
            <% if (requestError != null) { %><div class="alert" role="alert"><%= ((requestError) == null ? "" : String.valueOf((requestError)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")) %></div><% } %>
        </div>
        <% } %>
