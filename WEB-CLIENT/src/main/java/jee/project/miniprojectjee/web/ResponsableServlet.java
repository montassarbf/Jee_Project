package jee.project.miniprojectjee.web;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.ModePaiement;
import jee.project.miniprojectjee.models.Paiement;
import jee.project.miniprojectjee.models.Responsable;
import jee.project.miniprojectjee.models.Travail;
import jee.project.miniprojectjee.models.Utilisateur;
import jee.project.miniprojectjee.services.IPhotocopie;

@WebServlet("/responsable/*")
public class ResponsableServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ResponsableServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur user = verifierSession(req, resp);
        if (user == null) {
            return;
        }
        String chemin = req.getContextPath() + "/responsable";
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
            if (page.equals("caisse") && "csv".equals(req.getParameter("format"))) {
                telechargerPaiements(req, resp, service, (Responsable) user);
                return;
            }
            long centreId = ((Responsable) user).getCentre().getId();
            String jsp;
            switch ("/" + page) {
            case "/employes":
                req.setAttribute("employes", service.listerEmployes(centreId));
                jsp = "employes";
                break;
            case "/caisse":
                String jour = texte(req, "jour");
                if (jour.isEmpty()) {
                    jour = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
                }
                req.setAttribute("jour", jour);
                req.setAttribute("caisse", service.consulterCaisse(centreId, jour));
                req.setAttribute("travaux", service.listerTravauxCentre(centreId));
                req.setAttribute("paiements", filtrerPaiements(req, service, centreId));
                req.setAttribute("du", texte(req, "du"));
                req.setAttribute("au", texte(req, "au"));
                req.setAttribute("mode", texte(req, "mode"));
                req.setAttribute("q", texte(req, "q"));
                jsp = "caisse";
                break;
            case "/detail":
                Travail travail = service.getTravail(entierLong(req, "id"));
                if (travail.getCentre().getId() != centreId) {
                    throw new MetierException("Ce travail n'appartient pas à votre centre.");
                }
                req.setAttribute("travail", travail);
                jsp = "detail";
                break;
            default:
                req.setAttribute("travaux", service.listerTravauxCentre(centreId));
                jsp = "travaux";
                break;
            }
            req.getRequestDispatcher("/WEB-INF/jsp/responsable/" + jsp + ".jsp").forward(req, resp);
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
            long centreId = ((Responsable) user).getCentre().getId();
            String message;
            switch (action == null ? "" : action) {
            case "creerEmploye":
                service.creerEmploye(centreId, texte(req, "nom"), texte(req, "prenom"), texte(req, "email"),
                        texte(req, "telephone"), req.getParameter("mdp"));
                retour = "employes";
                message = "Employé créé.";
                break;
            case "supprimerEmploye":
                service.supprimerEmploye(centreId, entierLong(req, "id"));
                retour = "employes";
                message = "Employé supprimé.";
                break;
            case "verifierCaisse":
                String jour = texte(req, "jour");
                service.verifierCaisse(centreId, jour, user.getId());
                retour = "caisse&jour=" + jour;
                message = "Caisse vérifiée.";
                break;
            default:
                throw new MetierException("Action inconnue.");
            }
            session.setAttribute("flashSuccess", message);
        } catch (MetierException e) {
            if ("creerEmploye".equals(action)) {
                reafficherEmployes(req, resp, user, e.getMessage());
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

    private void reafficherEmployes(HttpServletRequest req, HttpServletResponse resp, Utilisateur user,
            String message) throws ServletException, IOException {
        try {
            req.setAttribute("employes", RmiClient.getService().listerEmployes(((Responsable) user).getCentre().getId()));
            req.setAttribute("user", user);
            req.setAttribute("chemin", req.getContextPath() + "/responsable");
            req.setAttribute("page", "employes");
            req.setAttribute("formNom", texte(req, "nom"));
            req.setAttribute("formPrenom", texte(req, "prenom"));
            req.setAttribute("formEmail", texte(req, "email"));
            req.setAttribute("formTelephone", texte(req, "telephone"));
            req.setAttribute("error", message);
            req.getRequestDispatcher("/WEB-INF/jsp/responsable/employes.jsp").forward(req, resp);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du réaffichage du formulaire employé", e);
            afficherErreur(req, resp, message);
        }
    }

    private void telechargerPaiements(HttpServletRequest req, HttpServletResponse resp, IPhotocopie service,
            Responsable responsable) throws Exception {
        long centreId = responsable.getCentre().getId();
        StringBuilder sb = new StringBuilder();
        sb.append("Paiement;Date;Heure;Travail;Client;Appliqué à;Mode;Montant (DT)\n");
        double total = 0;
        SimpleDateFormat jourFormat = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat heureFormat = new SimpleDateFormat("HH:mm");
        for (Paiement paiement : filtrerPaiements(req, service, centreId)) {
            sb.append(paiement.getReference()).append(';').append(jourFormat.format(paiement.getDate())).append(';')
                    .append(heureFormat.format(paiement.getDate())).append(';')
                    .append(csv(paiement.getReferenceTravail())).append(';').append(csv(paiement.getNomClient()))
                    .append(';').append(paiement.getNumeroLigne() == 0 ? "Ensemble du travail"
                            : "Ligne " + paiement.getNumeroLigne())
                    .append(';').append(paiement.estRemboursement() ? "Remboursement" : paiement.getMode().getLabel())
                    .append(';').append(nombre(paiement.getMontant())).append('\n');
            total += paiement.getMontant();
        }
        sb.append("TOTAL;;;;;;;").append(nombre(total)).append('\n');
        envoyerCsv(resp, "paiements-" + new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + ".csv",
                sb.toString());
    }

    Vector<Paiement> filtrerPaiements(HttpServletRequest req, IPhotocopie service, long centreId)
            throws Exception {
        String du = texte(req, "du");
        String au = texte(req, "au");
        LocalDate dateDebut = dateFiltre(du, "du");
        LocalDate dateFin = dateFiltre(au, "au");
        String modeValeur = texte(req, "mode");
        ModePaiement mode = null;
        if (!modeValeur.isEmpty()) {
            try {
                mode = ModePaiement.valueOf(modeValeur);
            } catch (IllegalArgumentException e) {
                throw new MetierException("Mode de paiement invalide.");
            }
        }
        String recherche = texte(req, "q").toLowerCase(Locale.ROOT);
        Vector<Paiement> paiementsCentre = service.listerPaiementsCentre(centreId);
        if (paiementsCentre == null) {
            throw new IllegalStateException("Le serveur RMI a retourné une liste de paiements nulle.");
        }
        Vector<Paiement> resultat = new Vector<Paiement>();
        for (Paiement paiement : paiementsCentre) {
            if (paiement == null) {
                continue;
            }
            Date datePaiement = paiement.getDate();
            if (dateDebut != null || dateFin != null) {
                if (datePaiement == null) {
                    continue;
                }
                LocalDate jourPaiement = datePaiement.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                if (dateDebut != null && jourPaiement.isBefore(dateDebut)) {
                    continue;
                }
                if (dateFin != null && jourPaiement.isAfter(dateFin)) {
                    continue;
                }
            }
            if (mode != null && paiement.getMode() != mode) {
                continue;
            }
            if (!recherche.isEmpty() && !(contient(paiement.getReference(), recherche)
                    || contient(paiement.getReferenceTravail(), recherche)
                    || contient(paiement.getNomClient(), recherche))) {
                continue;
            }
            resultat.add(paiement);
        }
        resultat.sort(Comparator.comparing(Paiement::getDate, Comparator.nullsLast(Comparator.reverseOrder())));
        return resultat;
    }

    private LocalDate dateFiltre(String valeur, String nom) throws MetierException {
        if (valeur.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(valeur);
        } catch (DateTimeParseException e) {
            throw new MetierException("Date invalide pour le filtre " + nom + " (format attendu : aaaa-mm-jj).");
        }
    }

    private boolean contient(String valeur, String recherche) {
        return valeur != null && valeur.toLowerCase(Locale.ROOT).contains(recherche);
    }

    private Utilisateur verifierSession(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Utilisateur user = session == null ? null : (Utilisateur) session.getAttribute("user");
        if (user == null || !user.getRole().equals("RESPONSABLE_CENTRE")) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        return user;
    }

    private String construireUrl(HttpServletRequest req, String retour) {
        String[] morceaux = retour.split("&", 2);
        String url = req.getContextPath() + "/responsable/" + morceaux[0];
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
        String contenu = valeur.replace("\"", "\"\"");
        return contenu.contains(";") || contenu.contains("\"") || contenu.contains("\n")
                ? "\"" + contenu + "\"" : contenu;
    }

    private String nombre(double valeur) {
        return String.format(Locale.FRANCE, "%.3f", valeur).replace("\u202f", "").replace("\u00a0", "");
    }

    private void afficherErreur(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("erreurMessage", message);
        req.getRequestDispatcher("/WEB-INF/jsp/erreur.jsp").forward(req, resp);
    }
}
