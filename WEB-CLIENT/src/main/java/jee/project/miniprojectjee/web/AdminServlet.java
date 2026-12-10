package jee.project.miniprojectjee.web;

import java.io.IOException;
import java.util.Vector;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import jee.project.miniprojectjee.models.Centre;
import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.RapportCentre;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

// Super administrateur : centres, responsables, comptes, rapports
@WebServlet("/admin/*")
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
            Vector<Utilisateur> utilisateurs = service.listerUtilisateurs();
            req.setAttribute("utilisateurs", utilisateurs);
            req.setAttribute("centres", service.listerCentres());
            // formulaire de modification si ?edit=id
            String edit = req.getParameter("edit");
            if (edit != null) {
                for (Utilisateur u : utilisateurs) {
                    if (String.valueOf(u.getId()).equals(edit)) {
                        req.setAttribute("compteEdit", u);
                    }
                }
            }
            return "comptes";
        }
        if (page.equals("rapports")) {
            req.setAttribute("rapport", service.rapportGlobal());
            return "rapports";
        }
        // page "centres" (avec formulaire de modification si ?edit=id)
        Vector<Centre> centres = service.listerCentres();
        req.setAttribute("centres", centres);
        String edit = req.getParameter("edit");
        if (edit != null) {
            for (Centre c : centres) {
                if (String.valueOf(c.getId()).equals(edit)) {
                    req.setAttribute("centreEdit", c);
                }
            }
        }
        return "centres";
    }

    // Téléchargement du rapport consolidé : /admin/rapports?format=csv
    protected boolean telecharger(HttpServletRequest req, HttpServletResponse resp, IPhotocopie service,
            Utilisateur user, String page) throws IOException, MetierException {
        if (!page.equals("rapports") || !"csv".equals(req.getParameter("format"))) {
            return false;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Centre;Ville;Travaux;Terminés;Livrés;Facturé (DT);Encaissé (DT);Reste à encaisser (DT)\n");
        int nb = 0, termines = 0, livres = 0;
        double facture = 0, encaisse = 0;
        try {
            for (RapportCentre r : service.rapportGlobal()) {
                sb.append(csv(r.getCentre().getNom())).append(';').append(csv(r.getCentre().getVille())).append(';')
                        .append(r.getNbTravaux()).append(';').append(r.getNbTermines()).append(';')
                        .append(r.getNbLivres()).append(';').append(nombre(r.getTotalFacture())).append(';')
                        .append(nombre(r.getTotalEncaisse())).append(';').append(nombre(r.getResteAEncaisser()))
                        .append('\n');
                nb += r.getNbTravaux();
                termines += r.getNbTermines();
                livres += r.getNbLivres();
                facture += r.getTotalFacture();
                encaisse += r.getTotalEncaisse();
            }
        } catch (java.rmi.RemoteException e) {
            throw new MetierException("Impossible de contacter le serveur RMI.");
        }
        sb.append("TOTAL;;").append(nb).append(';').append(termines).append(';').append(livres).append(';')
                .append(nombre(facture)).append(';').append(nombre(encaisse)).append(';')
                .append(nombre(facture - encaisse)).append('\n');
        envoyerCsv(resp, "rapport-centres-" + Util.jour(new java.util.Date()) + ".csv", sb.toString());
        return true;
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
        if ("creerCompte".equals(action)) {
            // le super administrateur crée un compte responsable ou employé pour un centre
            req.setAttribute("retour", "comptes");
            long centreId = entierLong(req, "centreId");
            if ("RESPONSABLE_CENTRE".equals(texte(req, "typeCompte"))) {
                service.creerResponsable(centreId, texte(req, "nom"), texte(req, "prenom"), texte(req, "email"),
                        texte(req, "telephone"), req.getParameter("mdp"));
                return "Compte responsable créé.";
            }
            service.creerEmploye(centreId, texte(req, "nom"), texte(req, "prenom"), texte(req, "email"),
                    texte(req, "telephone"), req.getParameter("mdp"));
            return "Compte employé créé.";
        }
        if ("modifierCompte".equals(action)) {
            long id = entierLong(req, "id");
            // en cas d'erreur on reste sur le formulaire de modification
            req.setAttribute("retour", "comptes&edit=" + id);
            long centreId = texte(req, "centreId").isEmpty() ? 0 : entierLong(req, "centreId");
            service.modifierCompte(id, texte(req, "nom"), texte(req, "prenom"), texte(req, "email"),
                    texte(req, "telephone"), req.getParameter("mdp"), centreId);
            req.setAttribute("retour", texte(req, "retourPage").equals("responsables") ? "responsables" : "comptes");
            return "Compte modifié.";
        }
        if ("changerEtat".equals(action)) {
            service.changerEtatCompte(entierLong(req, "id"));
            req.setAttribute("retour", "comptes");
            return "État du compte modifié.";
        }
        throw new MetierException("Action inconnue.");
    }
}
