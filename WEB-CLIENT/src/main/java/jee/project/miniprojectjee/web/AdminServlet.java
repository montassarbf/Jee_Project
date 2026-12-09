package jee.project.miniprojectjee.web;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

import jee.project.miniprojectjee.models.Centre;
import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

// Super administrateur : centres, responsables, comptes, rapports
@WebServlet("/admin")
public class AdminServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    protected String role() {
        return "SUPER_ADMIN";
    }

    protected String dossier() {
        return "admin";
    }

    protected String pageParDefaut() {
        return "centres";
    }

    protected String afficher(HttpServletRequest req, IPhotocopie service, Utilisateur user, String page)
            throws Exception {
        if (page.equals("responsables")) {
            req.setAttribute("responsables", service.listerResponsables());
            req.setAttribute("centres", service.listerCentres());
            return "responsables";
        }
        if (page.equals("comptes")) {
            req.setAttribute("utilisateurs", service.listerUtilisateurs());
            return "comptes";
        }
        if (page.equals("rapports")) {
            req.setAttribute("rapport", service.rapportGlobal());
            return "rapports";
        }
        // page "centres" (avec formulaire de modification si ?edit=id)
        req.setAttribute("centres", service.listerCentres());
        String edit = req.getParameter("edit");
        if (edit != null) {
            for (Centre c : service.listerCentres()) {
                if (String.valueOf(c.getId()).equals(edit)) {
                    req.setAttribute("centreEdit", c);
                }
            }
        }
        return "centres";
    }

    protected String traiter(HttpServletRequest req, IPhotocopie service, Utilisateur user, String action)
            throws Exception {
        if ("creerCentre".equals(action)) {
            service.creerCentre(texte(req, "code"), texte(req, "nom"), texte(req, "ville"), texte(req, "adresse"),
                    texte(req, "telephone"));
            req.setAttribute("retour", "centres");
            return "Centre créé.";
        }
        if ("modifierCentre".equals(action)) {
            service.modifierCentre(entierLong(req, "id"), texte(req, "nom"), texte(req, "ville"),
                    texte(req, "adresse"), texte(req, "telephone"), req.getParameter("actif") != null);
            req.setAttribute("retour", "centres");
            return "Centre modifié.";
        }
        if ("supprimerCentre".equals(action)) {
            service.supprimerCentre(entierLong(req, "id"));
            req.setAttribute("retour", "centres");
            return "Centre supprimé.";
        }
        if ("creerResponsable".equals(action)) {
            service.creerResponsable(entierLong(req, "centreId"), texte(req, "nom"), texte(req, "prenom"),
                    texte(req, "email"), texte(req, "telephone"), req.getParameter("mdp"));
            req.setAttribute("retour", "responsables");
            return "Responsable créé.";
        }
        if ("supprimerResponsable".equals(action)) {
            service.supprimerResponsable(entierLong(req, "id"));
            req.setAttribute("retour", "responsables");
            return "Responsable supprimé.";
        }
        if ("changerEtat".equals(action)) {
            service.changerEtatCompte(entierLong(req, "id"));
            req.setAttribute("retour", "comptes");
            return "État du compte modifié.";
        }
        throw new MetierException("Action inconnue.");
    }
}
