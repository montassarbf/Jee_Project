package jee.project.miniprojectjee.web;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Travail;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

// Client : demande un travail, consulte l'état, les paiements, le solde et le score de fidélité
@WebServlet("/client")
public class ClientServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    protected String role() {
        return "CLIENT";
    }

    protected String dossier() {
        return "client";
    }

    protected String pageParDefaut() {
        return "travaux";
    }

    protected String afficher(HttpServletRequest req, IPhotocopie service, Utilisateur user, String page)
            throws Exception {
        if (page.equals("demande")) {
            req.setAttribute("centres", service.listerCentres());
            return "demande";
        }
        if (page.equals("fidelite")) {
            req.setAttribute("compte", service.consulterFidelite(user.getId()));
            return "fidelite";
        }
        if (page.equals("detail")) {
            Travail t = service.getTravail(entierLong(req, "id"));
            if (t.getClient().getId() != user.getId()) {
                throw new MetierException("Ce travail ne vous appartient pas.");
            }
            req.setAttribute("travail", t);
            return "detail";
        }
        req.setAttribute("travaux", service.listerTravauxClient(user.getId()));
        return "travaux";
    }

    protected String traiter(HttpServletRequest req, IPhotocopie service, Utilisateur user, String action)
            throws Exception {
        if ("demanderTravail".equals(action)) {
            Travail t = service.demanderTravail(user.getId(), entierLong(req, "centreId"), texte(req, "description"),
                    entier(req, "quantite"));
            req.setAttribute("retour", "detail&id=" + t.getId());
            return "Demande " + t.getReference() + " envoyée au centre.";
        }
        if ("annulerTravail".equals(action)) {
            service.annulerTravail(user.getId(), entierLong(req, "travailId"));
            req.setAttribute("retour", "travaux");
            return "Travail annulé.";
        }
        throw new MetierException("Action inconnue.");
    }
}
