package jee.project.miniprojectjee.web;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Paiement;
import jee.project.miniprojectjee.models.Responsable;
import jee.project.miniprojectjee.models.Travail;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

// Responsable de centre : employés, suivi des travaux, caisse journalière
@WebServlet("/responsable/*")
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
        if (page.equals("caisse")) {
            String jour = texte(req, "jour");
            if (jour.isEmpty()) {
                jour = Util.jour(new Date());
            }
            req.setAttribute("jour", jour);
            req.setAttribute("caisse", service.consulterCaisse(centreId, jour));
            req.setAttribute("travaux", service.listerTravauxCentre(centreId));
            // historique des paiements avec filtres (du, au, mode, q)
            req.setAttribute("paiements", filtrerPaiements(req, service, centreId));
            req.setAttribute("du", texte(req, "du"));
            req.setAttribute("au", texte(req, "au"));
            req.setAttribute("mode", texte(req, "mode"));
            req.setAttribute("q", texte(req, "q"));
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

    // Téléchargement des paiements filtrés : /responsable/caisse?format=csv&du=...&au=...&mode=...&q=...
    protected boolean telecharger(HttpServletRequest req, HttpServletResponse resp, IPhotocopie service,
            Utilisateur user, String page) throws Exception {
        if (!page.equals("caisse") || !"csv".equals(req.getParameter("format"))) {
            return false;
        }
        long centreId = ((Responsable) user).getCentre().getId();
        StringBuilder sb = new StringBuilder();
        sb.append("Paiement;Date;Heure;Travail;Client;Appliqué à;Mode;Montant (DT)\n");
        double total = 0;
        SimpleDateFormat jourFormat = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat heureFormat = new SimpleDateFormat("HH:mm");
        for (Paiement p : filtrerPaiements(req, service, centreId)) {
            sb.append(p.getReference()).append(';').append(jourFormat.format(p.getDate())).append(';')
                    .append(heureFormat.format(p.getDate())).append(';').append(csv(p.getReferenceTravail()))
                    .append(';').append(csv(p.getNomClient())).append(';')
                    .append(p.getNumeroLigne() == 0 ? "Ensemble du travail" : "Ligne " + p.getNumeroLigne())
                    .append(';').append(p.estRemboursement() ? "Remboursement" : p.getMode().getLabel())
                    .append(';').append(nombre(p.getMontant())).append('\n');
            total += p.getMontant();
        }
        sb.append("TOTAL;;;;;;;").append(nombre(total)).append('\n');
        envoyerCsv(resp, "paiements-" + Util.jour(new Date()) + ".csv", sb.toString());
        return true;
    }

    // Filtre les paiements du centre : période (du/au), mode de paiement, texte (travail, client, paiement)
    private Vector<Paiement> filtrerPaiements(HttpServletRequest req, IPhotocopie service, long centreId)
            throws Exception {
        String du = texte(req, "du");
        String au = texte(req, "au");
        String mode = texte(req, "mode");
        String q = texte(req, "q").toLowerCase();
        Vector<Paiement> resultat = new Vector<Paiement>();
        for (Paiement p : service.listerPaiementsCentre(centreId)) {
            String jourPaiement = Util.jour(p.getDate());
            if (!du.isEmpty() && jourPaiement.compareTo(du) < 0) {
                continue;
            }
            if (!au.isEmpty() && jourPaiement.compareTo(au) > 0) {
                continue;
            }
            if (!mode.isEmpty() && !p.estRemboursement() && !p.getMode().name().equals(mode)) {
                continue;
            }
            if (!q.isEmpty() && !(p.getReferenceTravail().toLowerCase().contains(q)
                    || p.getNomClient().toLowerCase().contains(q) || p.getReference().toLowerCase().contains(q))) {
                continue;
            }
            resultat.add(0, p); // les plus récents en premier
        }
        return resultat;
    }

    protected String traiter(HttpServletRequest req, IPhotocopie service, Utilisateur user, String action)
            throws Exception {
        long centreId = ((Responsable) user).getCentre().getId();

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
