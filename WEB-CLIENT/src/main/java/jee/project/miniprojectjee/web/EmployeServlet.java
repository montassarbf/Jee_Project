package jee.project.miniprojectjee.web;

import java.util.Vector;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

import jee.project.miniprojectjee.models.Client;
import jee.project.miniprojectjee.models.Employe;
import jee.project.miniprojectjee.models.LigneTravail;
import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Priorite;
import jee.project.miniprojectjee.models.Travail;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

// Employé : enregistre les travaux, suit leur exécution et enregistre les paiements
@WebServlet("/employe/*")
public class EmployeServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    protected String role() {
        return "EMPLOYEE";
    }

    protected String dossier() {
        return "employe";
    }

    protected String pageParDefaut() {
        return "travaux";
    }

    protected String afficher(HttpServletRequest req, IPhotocopie service, Utilisateur user, String page)
            throws Exception {
        long centreId = ((Employe) user).getCentre().getId();

        if (page.equals("nouveau")) {
            req.setAttribute("clients", service.listerClients());
            return "nouveau";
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
        long employeId = user.getId();
        long travailId = 0;
        String retourDetail = null;
        if (req.getParameter("travailId") != null) {
            travailId = entierLong(req, "travailId");
            retourDetail = "detail&id=" + travailId;
            req.setAttribute("retour", retourDetail); // on revient sur le détail même en cas d'erreur
        }

        if ("creerTravail".equals(action)) {
            Travail t;
            req.setAttribute("retour", "nouveau"); // en cas d'erreur on reste sur le formulaire
            double prepaiement = decimalFacultatif(req, "prepaiement"); // facultatif
            String modePrepaiement = texte(req, "modePrepaiement");
            if ("COMPOSITE".equals(texte(req, "type"))) {
                t = service.creerTravailComposite(employeId, entierLong(req, "clientId"), texte(req, "description"),
                        lireLignes(req), prepaiement, modePrepaiement);
            } else {
                t = service.creerTravailSimple(employeId, entierLong(req, "clientId"), texte(req, "description"),
                        entier(req, "quantite"), decimal(req, "tarif"), prepaiement, modePrepaiement);
            }
            req.setAttribute("retour", "detail&id=" + t.getId());
            if (prepaiement > 0) {
                return "Travail " + t.getReference() + " enregistré avec un prépaiement de " + Util.dt(prepaiement) + ".";
            }
            return "Travail " + t.getReference() + " enregistré.";
        }
        if ("creerClient".equals(action)) {
            Client c = service.inscrireClient(texte(req, "nom"), texte(req, "prenom"), texte(req, "email"),
                    texte(req, "telephone"), req.getParameter("mdp"));
            req.setAttribute("retour", "nouveau&clientId=" + c.getId()); // le nouveau client sera déjà choisi
            return "Client " + c.getNomComplet() + " créé. Vous pouvez maintenant enregistrer son travail.";
        }
        if ("validerTravail".equals(action)) {
            service.validerTravail(travailId, employeId, lireTarifs(req));
            req.setAttribute("retour", retourDetail);
            return "Travail validé.";
        }
        if ("livrerTravail".equals(action)) {
            service.livrerTravail(travailId, employeId);
            req.setAttribute("retour", retourDetail);
            return "Travail livré au client.";
        }
        if ("annulerTravail".equals(action)) {
            Travail t = service.getTravail(travailId);
            double paye = t.getMontantPaye();
            service.annulerTravailParEmploye(travailId, employeId);
            req.setAttribute("retour", retourDetail);
            if (paye > 0) {
                return "Travail annulé. Un remboursement de " + Util.dt(paye) + " a été enregistré dans la caisse.";
            }
            return "Travail annulé.";
        }
        if ("demarrerTravail".equals(action)) {
            service.demarrerTravail(travailId, employeId);
            req.setAttribute("retour", retourDetail);
            return "Le traitement du travail a démarré.";
        }
        if ("demarrerLigne".equals(action)) {
            service.demarrerLigne(travailId, entier(req, "numeroLigne"), employeId);
            req.setAttribute("retour", retourDetail);
            return "Le traitement de la ligne a démarré.";
        }
        if ("enregistrerPaiement".equals(action)) {
            Travail t = service.enregistrerPaiement(travailId, employeId, entier(req, "numeroLigne"),
                    decimal(req, "montant"), texte(req, "mode"));
            req.setAttribute("retour", retourDetail);
            if (t.estTermine()) {
                return "Paiement enregistré. Le travail est entièrement payé : il est terminé et le score de fidélité du client est mis à jour.";
            }
            return "Paiement enregistré. Solde restant : " + Util.dt(t.getSoldeRestant()) + ".";
        }
        throw new MetierException("Action inconnue.");
    }

    // Lit les prix unitaires saisis à la validation (liste vide si aucun prix n'est demandé)
    private Vector<Double> lireTarifs(HttpServletRequest req) throws MetierException {
        Vector<Double> tarifs = new Vector<Double>();
        String[] valeurs = req.getParameterValues("tarif");
        if (valeurs == null) {
            return tarifs;
        }
        for (int i = 0; i < valeurs.length; i++) {
            try {
                tarifs.add(Double.parseDouble(valeurs[i].trim().replace(',', '.')));
            } catch (NumberFormatException e) {
                throw new MetierException("Prix " + (i + 1) + " invalide : saisissez un nombre (ex : 0.100).");
            }
        }
        return tarifs;
    }

    // Lit les lignes du formulaire (les lignes vides sont ignorées)
    private Vector<LigneTravail> lireLignes(HttpServletRequest req) throws MetierException {
        String[] descriptions = req.getParameterValues("ligneDescription");
        String[] quantites = req.getParameterValues("ligneQuantite");
        String[] tarifs = req.getParameterValues("ligneTarif");
        String[] priorites = req.getParameterValues("lignePriorite");
        Vector<LigneTravail> lignes = new Vector<LigneTravail>();
        if (descriptions == null) {
            return lignes;
        }
        for (int i = 0; i < descriptions.length; i++) {
            if (descriptions[i].trim().isEmpty() && quantites[i].trim().isEmpty() && tarifs[i].trim().isEmpty()) {
                continue;
            }
            try {
                int quantite = Integer.parseInt(quantites[i].trim());
                double tarif = Double.parseDouble(tarifs[i].trim().replace(',', '.'));
                Priorite priorite = Priorite.valueOf(priorites[i]);
                lignes.add(new LigneTravail(descriptions[i].trim(), quantite, tarif, priorite));
            } catch (Exception e) {
                throw new MetierException("Ligne " + (i + 1) + " invalide : vérifiez la quantité et le tarif.");
            }
        }
        return lignes;
    }
}
