package jee.project.miniprojectjee.web;

import java.io.IOException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import jee.project.miniprojectjee.models.LigneTravail;
import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Priorite;
import jee.project.miniprojectjee.models.Travail;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

@WebServlet("/client/*")
public class ClientServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ClientServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur user = verifierSession(req, resp);
        if (user == null) {
            return;
        }
        String chemin = req.getContextPath() + "/client";
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.sendRedirect(chemin + "/travaux");
            return;
        }
        String[] morceaux = (req.getServletPath() + pathInfo).split("/");
        String page = morceaux.length > 2 ? morceaux[2] : "travaux";
        if (!page.matches("[a-z]+")) {
            resp.sendRedirect(chemin + "/travaux");
            return;
        }
        if (morceaux.length > 3) {
            req.setAttribute("pathId", morceaux[3]);
        }
        req.setAttribute("user", user);
        req.setAttribute("chemin", chemin);
        req.setAttribute("page", page);
        try {
            IPhotocopie service = RmiClient.getService();
            String jsp;
            switch ("/" + page) {
            case "/demande":
                req.setAttribute("centres", service.listerCentres());
                jsp = "demande";
                break;
            case "/fidelite":
                req.setAttribute("compte", service.consulterFidelite(user.getId()));
                jsp = "fidelite";
                break;
            case "/detail":
                Travail travail = service.getTravail(entierLong(req, "id"));
                if (travail.getClient().getId() != user.getId()) {
                    throw new MetierException("Ce travail ne vous appartient pas.");
                }
                req.setAttribute("travail", travail);
                jsp = "detail";
                break;
            default:
                req.setAttribute("travaux", service.listerTravauxClient(user.getId()));
                jsp = "travaux";
                break;
            }
            req.getRequestDispatcher("/WEB-INF/jsp/client/" + jsp + ".jsp").forward(req, resp);
        } catch (MetierException e) {
            afficherErreur(req, resp, e.getMessage());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur serveur", e);
            afficherErreur(req, resp,
                    "Impossible de contacter le serveur RMI. Vérifiez qu'il est démarré (port 1099).");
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
        String retour = req.getParameter("retour");
        try {
            IPhotocopie service = RmiClient.getService();
            String message;
            switch (req.getParameter("action") == null ? "" : req.getParameter("action")) {
            case "demanderTravail":
                Travail travail;
                if ("COMPOSITE".equals(texte(req, "type"))) {
                    travail = service.demanderTravailComposite(user.getId(), entierLong(req, "centreId"),
                            texte(req, "description"), lireLignes(req));
                } else {
                    travail = service.demanderTravail(user.getId(), entierLong(req, "centreId"),
                            texte(req, "description"), entier(req, "quantite"));
                }
                retour = "detail&id=" + travail.getId();
                message = "Demande " + travail.getReference() + " envoyée au centre.";
                break;
            case "annulerTravail":
                service.annulerTravail(user.getId(), entierLong(req, "travailId"));
                retour = "travaux";
                message = "Travail annulé.";
                break;
            default:
                throw new MetierException("Action inconnue.");
            }
            session.setAttribute("flashSuccess", message);
        } catch (MetierException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur serveur", e);
            session.setAttribute("flashError",
                    "Impossible de contacter le serveur RMI. Vérifiez qu'il est démarré (port 1099).");
        }
        if (retour == null || !retour.matches("[a-zA-Z0-9_=&.-]+")) {
            retour = "travaux";
        }
        resp.sendRedirect(construireUrl(req, retour));
    }

    private Vector<LigneTravail> lireLignes(HttpServletRequest req) throws MetierException {
        String[] descriptions = req.getParameterValues("ligneDescription");
        String[] quantites = req.getParameterValues("ligneQuantite");
        String[] priorites = req.getParameterValues("lignePriorite");
        Vector<LigneTravail> lignes = new Vector<LigneTravail>();
        if (descriptions == null) {
            return lignes;
        }
        for (int i = 0; i < descriptions.length; i++) {
            if (descriptions[i].trim().isEmpty() && quantites[i].trim().isEmpty()) {
                continue;
            }
            try {
                int quantite = Integer.parseInt(quantites[i].trim());
                Priorite priorite = Priorite.valueOf(priorites[i]);
                lignes.add(new LigneTravail(descriptions[i].trim(), quantite, 0, priorite));
            } catch (Exception e) {
                throw new MetierException("Ligne " + (i + 1) + " invalide : vérifiez la quantité.");
            }
        }
        return lignes;
    }

    private Utilisateur verifierSession(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Utilisateur user = session == null ? null : (Utilisateur) session.getAttribute("user");
        if (user == null || !user.getRole().equals("CLIENT")) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        return user;
    }

    private String construireUrl(HttpServletRequest req, String retour) {
        String[] morceaux = retour.split("&", 2);
        String url = req.getContextPath() + "/client/" + morceaux[0];
        if (morceaux.length > 1) {
            if (morceaux[1].matches("id=[0-9]+")) {
                url += "/" + morceaux[1].substring(3);
            } else {
                url += "?" + morceaux[1];
            }
        }
        return url;
    }

    private String texte(HttpServletRequest req, String nom) {
        String valeur = req.getParameter(nom);
        if (valeur == null && nom.equals("id")) {
            valeur = (String) req.getAttribute("pathId");
        }
        return valeur == null ? "" : valeur.trim();
    }

    private long entierLong(HttpServletRequest req, String nom) throws MetierException {
        try {
            return Long.parseLong(texte(req, nom));
        } catch (NumberFormatException e) {
            throw new MetierException("Paramètre invalide : " + nom);
        }
    }

    private int entier(HttpServletRequest req, String nom) throws MetierException {
        try {
            return Integer.parseInt(texte(req, nom));
        } catch (NumberFormatException e) {
            throw new MetierException("Veuillez saisir un nombre entier valide.");
        }
    }

    private void afficherErreur(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("erreurMessage", message);
        req.getRequestDispatcher("/WEB-INF/jsp/erreur.jsp").forward(req, resp);
    }
}
