package jee.project.miniprojectjee.web;

import java.util.Date;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Outils;
import jee.project.miniprojectjee.models.Responsable;
import jee.project.miniprojectjee.models.Travail;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

// Responsable de centre : employés, validation des travaux, paiements, caisse journalière
@WebServlet("/responsable")
public class ResponsableServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    protected String role() {
        return "RESPONSABLE_CENTRE";
    }

    protected String dossier() {
        return "responsable";
    }

    protected String pageParDefaut() {
        return "travaux";
    }

    protected String afficher(HttpServletRequest req, IPhotocopie service, Utilisateur user, String page)
            throws Exception {
        long centreId = ((Responsable) user).getCentre().getId();

        if (page.equals("employes")) {
            req.setAttribute("employes", service.listerEmployes(centreId));
            return "employes";
        }
        if (page.equals("paiements")) {
            req.setAttribute("paiements", service.listerPaiementsCentre(centreId));
            req.setAttribute("travaux", service.listerTravauxCentre(centreId));
            return "paiements";
        }
        if (page.equals("caisse")) {
            String jour = texte(req, "jour");
            if (jour.isEmpty()) {
                jour = Outils.jour(new Date());
            }
            req.setAttribute("jour", jour);
            req.setAttribute("caisse", service.consulterCaisse(centreId, jour));
            return "caisse";
        }
        if (page.equals("detail")) {
            Travail t = service.getTravail(entierLong(req, "id"));
            if (t.getCentre().getId() != centreId) {
                throw new MetierException("Ce travail n'appartient pas à votre centre.");
            }
            req.setAttribute("travail", t);
            return "detail";
        }
        req.setAttribute("travaux", service.listerTravauxCentre(centreId));
        return "travaux";
    }

    protected String traiter(HttpServletRequest req, IPhotocopie service, Utilisateur user, String action)
            throws Exception {
        long centreId = ((Responsable) user).getCentre().getId();

        if ("validerTravail".equals(action)) {
            service.validerTravail(entierLong(req, "travailId"), user.getId());
            return "Travail validé.";
        }
        if ("creerEmploye".equals(action)) {
            service.creerEmploye(centreId, texte(req, "nom"), texte(req, "prenom"), texte(req, "email"),
                    texte(req, "telephone"), req.getParameter("mdp"));
            req.setAttribute("retour", "employes");
            return "Employé créé.";
        }
        if ("supprimerEmploye".equals(action)) {
            service.supprimerEmploye(centreId, entierLong(req, "id"));
            req.setAttribute("retour", "employes");
            return "Employé supprimé.";
        }
        if ("verifierCaisse".equals(action)) {
            String jour = texte(req, "jour");
            service.verifierCaisse(centreId, jour, user.getId());
            req.setAttribute("retour", "caisse&jour=" + jour);
            return "Caisse vérifiée.";
        }
        throw new MetierException("Action inconnue.");
    }
}
