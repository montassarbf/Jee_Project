package jee.project.miniprojectjee.web;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

// Contrôleur commun : vérifie la session, appelle le serveur RMI et choisit la JSP.
// Chaque acteur (admin, responsable, employé, client) a son servlet qui hérite de cette classe.
// URLs : /admin/centres, /employe/detail/12, /responsable/caisse ...
public abstract class BaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(BaseServlet.class.getName());

    // Rôle autorisé : SUPER_ADMIN, RESPONSABLE_CENTRE, EMPLOYEE ou CLIENT
    protected abstract String role();

    // Nom du dossier des JSP et de l'URL : "admin", "responsable", "employe", "client"
    protected abstract String dossier();

    protected abstract String pageParDefaut();

    // Prépare les données de la page demandée et retourne le nom de la JSP
    protected abstract String afficher(HttpServletRequest req, IPhotocopie service, Utilisateur user, String page)
            throws Exception;

    // Exécute une action (formulaire POST) et retourne le message de succès
    protected abstract String traiter(HttpServletRequest req, IPhotocopie service, Utilisateur user, String action)
            throws Exception;

    // Téléchargement (CSV) : retourne true si la réponse a été écrite par cette méthode
    protected boolean telecharger(HttpServletRequest req, HttpServletResponse resp, IPhotocopie service,
            Utilisateur user, String page) throws Exception {
        return false;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur user = verifierSession(req, resp);
        if (user == null) {
            return;
        }
        String chemin = req.getContextPath() + "/" + dossier();

        // /admin -> /admin/centres ; /employe/detail/12 -> page = detail, id = 12
        String info = req.getPathInfo();
        if (info == null || info.equals("/")) {
            resp.sendRedirect(chemin + "/" + pageParDefaut());
            return;
        }
        String[] morceaux = info.substring(1).split("/");
        String page = morceaux[0];
        if (!page.matches("[a-z]+")) {
            resp.sendRedirect(chemin + "/" + pageParDefaut());
            return;
        }
        if (morceaux.length > 1) {
            req.setAttribute("pathId", morceaux[1]);
        }
        req.setAttribute("user", user);
        req.setAttribute("chemin", chemin);
        req.setAttribute("page", page);

        try {
            IPhotocopie service = RmiClient.getService();
            if (telecharger(req, resp, service, user, page)) {
                return;
            }
            String jsp = afficher(req, service, user, page);
            req.getRequestDispatcher("/WEB-INF/jsp/" + dossier() + "/" + jsp + ".jsp").forward(req, resp);
        } catch (MetierException e) {
            req.setAttribute("erreurMessage", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/erreur.jsp").forward(req, resp);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur serveur", e);
            req.setAttribute("erreurMessage",
                    "Impossible de contacter le serveur RMI. Vérifiez qu'il est démarré (port 1099).");
            req.getRequestDispatcher("/WEB-INF/jsp/erreur.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Utilisateur user = verifierSession(req, resp);
        if (user == null) {
            return;
        }
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        try {
            IPhotocopie service = RmiClient.getService();
            String message = traiter(req, service, user, action);
            session.setAttribute("flashSuccess", message);
        } catch (MetierException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur serveur", e);
            session.setAttribute("flashError",
                    "Impossible de contacter le serveur RMI. Vérifiez qu'il est démarré (port 1099).");
        }

        // Après un POST on redirige (le message est affiché une seule fois).
        // "retour" a la forme  page  ou  page&id=12  ou  page&cle=valeur
        String retour = (String) req.getAttribute("retour");
        if (retour == null) {
            retour = req.getParameter("retour");
        }
        if (retour == null || !retour.matches("[a-zA-Z0-9_=&.-]+")) {
            retour = pageParDefaut();
        }
        resp.sendRedirect(construireUrl(req, retour));
    }

    // "detail&id=12" -> /contexte/employe/detail/12 ; "caisse&jour=2026-01-05" -> /contexte/responsable/caisse?jour=...
    private String construireUrl(HttpServletRequest req, String retour) {
        String[] p = retour.split("&", 2);
        String url = req.getContextPath() + "/" + dossier() + "/" + p[0];
        if (p.length > 1) {
            if (p[1].matches("id=[0-9]+")) {
                url = url + "/" + p[1].substring(3);
            } else {
                url = url + "?" + p[1];
            }
        }
        return url;
    }

    // Retourne l'utilisateur connecté, ou null (et redirige vers la connexion)
    private Utilisateur verifierSession(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Utilisateur user = null;
        if (session != null) {
            user = (Utilisateur) session.getAttribute("user");
        }
        if (user == null || !user.getRole().equals(role())) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return null;
        }
        return user;
    }

    // ---------- lecture des paramètres ----------
    protected String texte(HttpServletRequest req, String nom) {
        String v = req.getParameter(nom);
        if (v == null && nom.equals("id")) {
            v = (String) req.getAttribute("pathId"); // identifiant placé dans l'URL : /detail/12
        }
        return v == null ? "" : v.trim();
    }

    protected long entierLong(HttpServletRequest req, String nom) throws MetierException {
        try {
            return Long.parseLong(texte(req, nom));
        } catch (NumberFormatException e) {
            throw new MetierException("Paramètre invalide : " + nom);
        }
    }

    protected int entier(HttpServletRequest req, String nom) throws MetierException {
        try {
            return Integer.parseInt(texte(req, nom));
        } catch (NumberFormatException e) {
            throw new MetierException("Veuillez saisir un nombre entier valide.");
        }
    }

    protected double decimal(HttpServletRequest req, String nom) throws MetierException {
        try {
            return Double.parseDouble(texte(req, nom).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new MetierException("Veuillez saisir un montant valide.");
        }
    }

    // Montant facultatif : champ vide = 0
    protected double decimalFacultatif(HttpServletRequest req, String nom) throws MetierException {
        if (texte(req, nom).isEmpty()) {
            return 0;
        }
        return decimal(req, nom);
    }

    // ---------- téléchargement CSV (s'ouvre directement dans Excel) ----------
    protected void envoyerCsv(HttpServletResponse resp, String nomFichier, String contenu) throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + nomFichier + "\"");
        resp.getWriter().write("\uFEFF"); // BOM pour qu'Excel lise bien les accents
        resp.getWriter().write(contenu);
    }

    // Protège une valeur pour le CSV (séparateur ;)
    protected String csv(String valeur) {
        if (valeur == null) {
            return "";
        }
        String v = valeur.replace("\"", "\"\"");
        if (v.contains(";") || v.contains("\"") || v.contains("\n")) {
            return "\"" + v + "\"";
        }
        return v;
    }

    // 12.5 -> "12,500" (virgule décimale pour Excel en français)
    protected String nombre(double valeur) {
        return String.format(java.util.Locale.FRANCE, "%.3f", valeur).replace("\u202f", "").replace("\u00a0", "");
    }
}
