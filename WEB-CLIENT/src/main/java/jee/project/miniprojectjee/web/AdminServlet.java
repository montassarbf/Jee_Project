package jee.project.miniprojectjee.web;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import jee.project.miniprojectjee.models.Centre;
import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.RapportCentre;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(AdminServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur user = verifierSession(req, resp);
        if (user == null) {
            return;
        }
        String chemin = req.getContextPath() + "/admin";
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.sendRedirect(chemin + "/centres");
            return;
        }
        String[] morceaux = (req.getServletPath() + pathInfo).split("/");
        String page = morceaux.length > 2 ? morceaux[2] : "centres";
        if (!page.matches("[a-z]+")) {
            resp.sendRedirect(chemin + "/centres");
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
            if (page.equals("rapports") && "csv".equals(req.getParameter("format"))) {
                telechargerRapport(resp, service);
                return;
            }
            String jsp;
            switch ("/" + page) {
            case "/responsables":
                req.setAttribute("responsables", service.listerResponsables());
                req.setAttribute("centres", service.listerCentres());
                jsp = "responsables";
                break;
            case "/comptes":
                Vector<Utilisateur> utilisateurs = service.listerUtilisateurs();
                req.setAttribute("utilisateurs", utilisateurs);
                req.setAttribute("centres", service.listerCentres());
                chargerCompteEnEdition(req, utilisateurs);
                jsp = "comptes";
                break;
            case "/rapports":
                req.setAttribute("rapport", service.rapportGlobal());
                jsp = "rapports";
                break;
            default:
                chargerCentres(req, service);
                jsp = "centres";
                break;
            }
            req.getRequestDispatcher("/WEB-INF/jsp/admin/" + jsp + ".jsp").forward(req, resp);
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
        try {
            IPhotocopie service = RmiClient.getService();
            switch (action == null ? "" : action) {
            case "creerCentre":
                service.creerCentre(texte(req, "code"), texte(req, "nom"), texte(req, "ville"),
                        texte(req, "adresse"), texte(req, "telephone"));
                retour = "centres";
                session.setAttribute("flashSuccess", "Centre créé.");
                break;
            case "modifierCentre":
                service.modifierCentre(entierLong(req, "id"), texte(req, "nom"), texte(req, "ville"),
                        texte(req, "adresse"), texte(req, "telephone"), req.getParameter("actif") != null);
                retour = "centres";
                session.setAttribute("flashSuccess", "Centre modifié.");
                break;
            case "supprimerCentre":
                service.supprimerCentre(entierLong(req, "id"));
                retour = "centres";
                session.setAttribute("flashSuccess", "Centre supprimé.");
                break;
            case "creerResponsable":
                service.creerResponsable(entierLong(req, "centreId"), texte(req, "nom"), texte(req, "prenom"),
                        texte(req, "email"), texte(req, "telephone"), req.getParameter("mdp"));
                retour = "responsables";
                session.setAttribute("flashSuccess", "Responsable créé.");
                break;
            case "supprimerResponsable":
                service.supprimerResponsable(entierLong(req, "id"));
                retour = "responsables";
                session.setAttribute("flashSuccess", "Responsable supprimé.");
                break;
            case "creerCompte":
                long centreId = entierLong(req, "centreId");
                switch (texte(req, "typeCompte")) {
                case "RESPONSABLE_CENTRE":
                    service.creerResponsable(centreId, texte(req, "nom"), texte(req, "prenom"), texte(req, "email"),
                            texte(req, "telephone"), req.getParameter("mdp"));
                    session.setAttribute("flashSuccess", "Compte responsable créé.");
                    break;
                case "EMPLOYEE":
                    service.creerEmploye(centreId, texte(req, "nom"), texte(req, "prenom"), texte(req, "email"),
                            texte(req, "telephone"), req.getParameter("mdp"));
                    session.setAttribute("flashSuccess", "Compte employé créé.");
                    break;
                default:
                    throw new MetierException("Type de compte invalide.");
                }
                retour = "comptes";
                break;
            case "modifierCompte":
                long id = entierLong(req, "id");
                long nouveauCentre = texte(req, "centreId").isEmpty() ? 0 : entierLong(req, "centreId");
                service.modifierCompte(id, texte(req, "nom"), texte(req, "prenom"), texte(req, "email"),
                        texte(req, "telephone"), req.getParameter("mdp"), nouveauCentre);
                retour = "responsables".equals(texte(req, "retourPage")) ? "responsables" : "comptes";
                session.setAttribute("flashSuccess", "Compte modifié.");
                break;
            case "changerEtat":
                service.changerEtatCompte(entierLong(req, "id"));
                retour = "comptes";
                session.setAttribute("flashSuccess", "État du compte modifié.");
                break;
            default:
                throw new MetierException("Action inconnue.");
            }
        } catch (MetierException e) {
            if (estActionCompteOuTelephone(action)) {
                reafficherFormulaire(req, resp, user, action, e.getMessage());
                return;
            }
            session.setAttribute("flashError", e.getMessage());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur serveur", e);
            session.setAttribute("flashError",
                    "Impossible de contacter le serveur RMI. Vérifiez qu'il est démarré (port 1099).");
        }
        if (retour == null || !retour.matches("[a-zA-Z0-9_=&.-]+")) {
            retour = "centres";
        }
        resp.sendRedirect(construireUrl(req, retour));
    }

    private void chargerCentres(HttpServletRequest req, IPhotocopie service) throws Exception {
        Vector<Centre> centres = service.listerCentres();
        req.setAttribute("centres", centres);
        String edit = req.getParameter("edit");
        if (edit != null) {
            for (Centre centre : centres) {
                if (String.valueOf(centre.getId()).equals(edit)) {
                    req.setAttribute("centreEdit", centre);
                }
            }
        }
    }

    private void chargerCompteEnEdition(HttpServletRequest req, Vector<Utilisateur> utilisateurs) {
        String edit = req.getParameter("edit");
        if (edit != null) {
            for (Utilisateur utilisateur : utilisateurs) {
                if (String.valueOf(utilisateur.getId()).equals(edit)) {
                    req.setAttribute("compteEdit", utilisateur);
                }
            }
        }
    }

    private void telechargerRapport(HttpServletResponse resp, IPhotocopie service) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("Centre;Ville;Travaux;Terminés;Livrés;Facturé (DT);Encaissé (DT);Reste à encaisser (DT)\n");
        int nb = 0, termines = 0, livres = 0;
        double facture = 0, encaisse = 0;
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
        sb.append("TOTAL;;").append(nb).append(';').append(termines).append(';').append(livres).append(';')
                .append(nombre(facture)).append(';').append(nombre(encaisse)).append(';')
                .append(nombre(facture - encaisse)).append('\n');
        envoyerCsv(resp, "rapport-centres-" + new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + ".csv",
                sb.toString());
    }

    private boolean estActionCompteOuTelephone(String action) {
        return "creerCentre".equals(action) || "modifierCentre".equals(action)
                || "creerResponsable".equals(action) || "creerCompte".equals(action)
                || "modifierCompte".equals(action);
    }

    private void reafficherFormulaire(HttpServletRequest req, HttpServletResponse resp, Utilisateur user,
            String action, String message) throws ServletException, IOException {
        String page;
        String jsp;
        try {
            IPhotocopie service = RmiClient.getService();
            req.setAttribute("formNom", texte(req, "nom"));
            req.setAttribute("formPrenom", texte(req, "prenom"));
            req.setAttribute("formEmail", texte(req, "email"));
            req.setAttribute("formTelephone", texte(req, "telephone"));
            req.setAttribute("formAdresse", texte(req, "adresse"));
            req.setAttribute("formVille", texte(req, "ville"));
            req.setAttribute("formCode", texte(req, "code"));
            req.setAttribute("formCentreId", texte(req, "centreId"));
            req.setAttribute("formTypeCompte", texte(req, "typeCompte"));
            req.setAttribute("formActif", req.getParameter("actif") != null);
            req.setAttribute("user", user);
            req.setAttribute("chemin", req.getContextPath() + "/admin");
            if ("creerCentre".equals(action) || "modifierCentre".equals(action)) {
                page = "centres";
                chargerCentres(req, service);
                if ("modifierCentre".equals(action)) {
                    req.setAttribute("edit", req.getParameter("id"));
                    req.setAttribute("centreEdit", chercherCentre(service.listerCentres(), req.getParameter("id")));
                }
            } else if ("creerResponsable".equals(action)) {
                page = "responsables";
                req.setAttribute("responsables", service.listerResponsables());
                req.setAttribute("centres", service.listerCentres());
            } else {
                page = "comptes";
                Vector<Utilisateur> utilisateurs = service.listerUtilisateurs();
                req.setAttribute("utilisateurs", utilisateurs);
                req.setAttribute("centres", service.listerCentres());
                if ("modifierCompte".equals(action)) {
                    req.setAttribute("compteEdit", chercherUtilisateur(utilisateurs, req.getParameter("id")));
                    req.setAttribute("retourPage", texte(req, "retourPage"));
                }
            }
            req.setAttribute("page", page);
            req.setAttribute("error", message);
            jsp = "/WEB-INF/jsp/admin/" + page + ".jsp";
            req.getRequestDispatcher(jsp).forward(req, resp);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la réaffichage du formulaire", e);
            req.setAttribute("erreurMessage", message);
            req.getRequestDispatcher("/WEB-INF/jsp/erreur.jsp").forward(req, resp);
        }
    }

    private Centre chercherCentre(Vector<Centre> centres, String id) {
        if (id != null) {
            for (Centre centre : centres) {
                if (String.valueOf(centre.getId()).equals(id)) {
                    return centre;
                }
            }
        }
        return null;
    }

    private Utilisateur chercherUtilisateur(Vector<Utilisateur> utilisateurs, String id) {
        if (id != null) {
            for (Utilisateur utilisateur : utilisateurs) {
                if (String.valueOf(utilisateur.getId()).equals(id)) {
                    return utilisateur;
                }
            }
        }
        return null;
    }

    private void afficherErreur(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("erreurMessage", message);
        req.getRequestDispatcher("/WEB-INF/jsp/erreur.jsp").forward(req, resp);
    }

    private Utilisateur verifierSession(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Utilisateur user = session == null ? null : (Utilisateur) session.getAttribute("user");
        if (user == null || !user.getRole().equals("SUPER_ADMIN")) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        return user;
    }

    private String construireUrl(HttpServletRequest req, String retour) {
        String[] morceaux = retour.split("&", 2);
        String url = req.getContextPath() + "/admin/" + morceaux[0];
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

    private void envoyerCsv(HttpServletResponse resp, String nomFichier, String contenu) throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + nomFichier + "\"");
        resp.getWriter().write("\uFEFF");
        resp.getWriter().write(contenu);
    }

    private String csv(String valeur) {
        if (valeur == null) {
            return "";
        }
        String v = valeur.replace("\"", "\"\"");
        return v.contains(";") || v.contains("\"") || v.contains("\n") ? "\"" + v + "\"" : v;
    }

    private String nombre(double valeur) {
        return String.format(java.util.Locale.FRANCE, "%.3f", valeur).replace("\u202f", "").replace("\u00a0", "");
    }
}
