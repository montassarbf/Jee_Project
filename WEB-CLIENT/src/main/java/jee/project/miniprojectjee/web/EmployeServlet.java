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

import jee.project.miniprojectjee.models.Client;
import jee.project.miniprojectjee.models.Employe;
import jee.project.miniprojectjee.models.LigneTravail;
import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Priorite;
import jee.project.miniprojectjee.models.Travail;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

@WebServlet("/employe/*")
public class EmployeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(EmployeServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur user = verifierSession(req, resp);
        if (user == null) {
            return;
        }
        String chemin = req.getContextPath() + "/employe";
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
            case "/nouveau":
                req.setAttribute("clients", service.listerClients());
                jsp = "nouveau";
                break;
            case "/detail":
                Travail travail = service.getTravail(entierLong(req, "id"));
                if (travail.getCentre().getId() != ((Employe) user).getCentre().getId()) {
                    throw new MetierException("Ce travail n'appartient pas à votre centre.");
                }
                req.setAttribute("travail", travail);
                jsp = "detail";
                break;
            default:
                req.setAttribute("travaux", service.listerTravauxCentre(((Employe) user).getCentre().getId()));
                jsp = "travaux";
                break;
            }
            req.getRequestDispatcher("/jsp/employe/" + jsp + ".jsp").forward(req, resp);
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
        String action = req.getParameter("action");
        String retour = req.getParameter("retour");
        if (req.getParameter("travailId") != null) {
            retour = "detail&id=" + req.getParameter("travailId");
        }
        IPhotocopie service = null;
        try {
            service = RmiClient.getService();
            long employeId = user.getId();
            long travailId = req.getParameter("travailId") == null ? 0 : entierLong(req, "travailId");
            String message;
            switch (action == null ? "" : action) {
            case "creerTravail": {
                retour = "nouveau";
                double prepaiement = decimalFacultatif(req, "prepaiement");
                Travail nouveau;
                if ("COMPOSITE".equals(texte(req, "type"))) {
                    nouveau = service.creerTravailComposite(employeId, entierLong(req, "clientId"),
                            texte(req, "description"), lireLignes(req), prepaiement,
                            texte(req, "modePrepaiement"));
                } else {
                    nouveau = service.creerTravailSimple(employeId, entierLong(req, "clientId"),
                            texte(req, "description"), entier(req, "quantite"), decimal(req, "tarif"), prepaiement,
                            texte(req, "modePrepaiement"));
                }
                retour = "detail&id=" + nouveau.getId();
                if (prepaiement > 0) {
                    message = "Travail " + nouveau.getReference() + " enregistré avec un prépaiement de "
                            + montant(prepaiement) + ".";
                } else {
                    message = "Travail " + nouveau.getReference() + " enregistré.";
                }
                break;
            }
            case "creerClient":
                Client client = service.inscrireClient(texte(req, "nom"), texte(req, "prenom"), texte(req, "email"),
                        texte(req, "telephone"), req.getParameter("mdp"));
                retour = "nouveau&clientId=" + client.getId();
                message = "Client " + client.getNomComplet()
                        + " créé. Vous pouvez maintenant enregistrer son travail.";
                break;
            case "validerTravail":
                service.validerTravail(travailId, employeId, lireTarifs(req));
                retour = "detail&id=" + travailId;
                message = "Travail validé.";
                break;
            case "livrerTravail":
                service.livrerTravail(travailId, employeId);
                retour = "detail&id=" + travailId;
                message = "Travail livré au client.";
                break;
            case "annulerTravail":
                service.annulerTravailParEmploye(travailId, employeId);
                retour = "detail&id=" + travailId;
                message = "Travail annulé.";
                break;
            case "demarrerTravail":
                service.demarrerTravail(travailId, employeId);
                retour = "detail&id=" + travailId;
                message = "Le traitement du travail a démarré.";
                break;
            case "demarrerLigne":
                service.demarrerLigne(travailId, entier(req, "numeroLigne"), employeId);
                retour = "detail&id=" + travailId;
                message = "Le traitement de la ligne a démarré.";
                break;
            case "enregistrerPaiement":
                Travail travail = service.enregistrerPaiement(travailId, employeId, entier(req, "numeroLigne"),
                        decimal(req, "montant"), texte(req, "mode"));
                retour = "detail&id=" + travailId;
                if (travail.estTermine()) {
                    message = "Paiement enregistré. Le travail est entièrement payé : il est terminé et le score de fidélité du client est mis à jour.";
                } else {
                    message = "Paiement enregistré. Solde restant : " + montant(travail.getSoldeRestant()) + ".";
                }
                break;
            default:
                throw new MetierException("Action inconnue.");
            }
            session.setAttribute("flashSuccess", message);
        } catch (MetierException e) {
            if ("creerClient".equals(action)) {
                reafficherNouveauClient(req, resp, user, e.getMessage());
                return;
            }
            if ("creerTravail".equals(action) && service != null) {
                reafficherNouveauTravail(req, resp, user, service, e.getMessage());
                return;
            }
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

    private void reafficherNouveauClient(HttpServletRequest req, HttpServletResponse resp, Utilisateur user,
            String message) throws ServletException, IOException {
        try {
            req.setAttribute("clients", RmiClient.getService().listerClients());
            req.setAttribute("user", user);
            req.setAttribute("chemin", req.getContextPath() + "/employe");
            req.setAttribute("page", "nouveau");
            req.setAttribute("formNom", texte(req, "nom"));
            req.setAttribute("formPrenom", texte(req, "prenom"));
            req.setAttribute("formEmail", texte(req, "email"));
            req.setAttribute("formTelephone", texte(req, "telephone"));
            req.setAttribute("error", message);
            req.getRequestDispatcher("/jsp/employe/nouveau.jsp").forward(req, resp);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du réaffichage du formulaire client", e);
            afficherErreur(req, resp, message);
        }
    }

    private void reafficherNouveauTravail(HttpServletRequest req, HttpServletResponse resp, Utilisateur user,
            IPhotocopie service, String message) throws ServletException, IOException {
        req.setAttribute("user", user);
        req.setAttribute("chemin", req.getContextPath() + "/employe");
        req.setAttribute("page", "nouveau");
        req.setAttribute("erreurFormulaire", message);
        req.setAttribute("clientIdSaisi", req.getParameter("clientId"));
        req.setAttribute("descriptionSaisie", req.getParameter("description"));
        req.setAttribute("typeSaisi", req.getParameter("type"));
        req.setAttribute("quantiteSaisie", req.getParameter("quantite"));
        req.setAttribute("tarifSaisi", req.getParameter("tarif"));
        req.setAttribute("prepaiementSaisi", req.getParameter("prepaiement"));
        req.setAttribute("modePrepaiementSaisi", req.getParameter("modePrepaiement"));
        req.setAttribute("ligneDescriptionsSaisies", req.getParameterValues("ligneDescription"));
        req.setAttribute("ligneQuantitesSaisies", req.getParameterValues("ligneQuantite"));
        req.setAttribute("ligneTarifsSaisis", req.getParameterValues("ligneTarif"));
        req.setAttribute("lignePrioritesSaisies", req.getParameterValues("lignePriorite"));
        try {
            req.setAttribute("clients", service.listerClients());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du réaffichage du formulaire de travail", e);
            afficherErreur(req, resp,
                    "Impossible de recharger les clients. Vérifiez que le serveur RMI est démarré (port 1099).");
            return;
        }
        req.getRequestDispatcher("/jsp/employe/nouveau.jsp").forward(req, resp);
    }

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
            String description = valeurLigne(descriptions, i);
            String quantiteSaisie = valeurLigne(quantites, i);
            String tarifSaisi = valeurLigne(tarifs, i);
            String prioriteSaisie = valeurLigne(priorites, i);
            if (description.isEmpty() && quantiteSaisie.isEmpty() && tarifSaisi.isEmpty()) {
                continue;
            }
            try {
                int quantite = Integer.parseInt(quantiteSaisie);
                double tarif = Double.parseDouble(tarifSaisi.replace(',', '.'));
                Priorite priorite = Priorite.valueOf(prioriteSaisie);
                lignes.add(new LigneTravail(description, quantite, tarif, priorite));
            } catch (Exception e) {
                throw new MetierException("Ligne " + (i + 1) + " invalide : vérifiez la quantité et le tarif.");
            }
        }
        return lignes;
    }

    private String valeurLigne(String[] valeurs, int index) {
        return valeurs == null || index >= valeurs.length || valeurs[index] == null ? "" : valeurs[index].trim();
    }

    private Utilisateur verifierSession(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Utilisateur user = session == null ? null : (Utilisateur) session.getAttribute("user");
        if (user == null || !user.getRole().equals("EMPLOYEE")) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        return user;
    }

    private String construireUrl(HttpServletRequest req, String retour) {
        String[] morceaux = retour.split("&", 2);
        String url = req.getContextPath() + "/employe/" + morceaux[0];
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

    private double decimal(HttpServletRequest req, String nom) throws MetierException {
        try {
            return Double.parseDouble(texte(req, nom).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new MetierException("Veuillez saisir un montant valide.");
        }
    }

    private double decimalFacultatif(HttpServletRequest req, String nom) throws MetierException {
        return texte(req, nom).isEmpty() ? 0 : decimal(req, nom);
    }

    private String montant(double valeur) {
        return String.format(java.util.Locale.FRANCE, "%.3f DT", valeur);
    }

    private void afficherErreur(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("erreurMessage", message);
        req.getRequestDispatcher("/jsp/erreur.jsp").forward(req, resp);
    }
}
