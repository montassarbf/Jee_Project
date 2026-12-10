package jee.project.miniprojectjee.web;

import java.util.Vector;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

import jee.project.miniprojectjee.models.LigneTravail;
import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Priorite;
import jee.project.miniprojectjee.models.Travail;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

// Client : demande un travail, consulte l'état, les paiements, le solde et le score de fidélité
@WebServlet("/client/*")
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
            Travail t;
            if ("COMPOSITE".equals(texte(req, "type"))) {
                t = service.demanderTravailComposite(user.getId(), entierLong(req, "centreId"),
                        texte(req, "description"), lireLignes(req));
            } else {
                t = service.demanderTravail(user.getId(), entierLong(req, "centreId"), texte(req, "description"),
                        entier(req, "quantite"));
            }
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

    // Lit les lignes du formulaire (les lignes vides sont ignorées) ; le client ne saisit pas de tarif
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
                // tarif 0 : il est remplacé par le tarif par défaut côté serveur
                lignes.add(new LigneTravail(descriptions[i].trim(), quantite, 0, priorite));
            } catch (Exception e) {
                throw new MetierException("Ligne " + (i + 1) + " invalide : vérifiez la quantité.");
            }
        }
        return lignes;
    }
}
