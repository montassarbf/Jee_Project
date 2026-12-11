package jee.project.miniprojectjee.services;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

import jee.project.miniprojectjee.models.CaisseJournaliere;
import jee.project.miniprojectjee.models.Centre;
import jee.project.miniprojectjee.models.Client;
import jee.project.miniprojectjee.models.CompteFidelite;
import jee.project.miniprojectjee.models.Employe;
import jee.project.miniprojectjee.models.LigneTravail;
import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.ModePaiement;
import jee.project.miniprojectjee.models.Paiement;
import jee.project.miniprojectjee.models.Priorite;
import jee.project.miniprojectjee.models.RapportCentre;
import jee.project.miniprojectjee.models.Responsable;
import jee.project.miniprojectjee.models.StatutTravail;
import jee.project.miniprojectjee.models.SuperAdministrateur;
import jee.project.miniprojectjee.models.Travail;
import jee.project.miniprojectjee.models.TravailComposite;
import jee.project.miniprojectjee.models.TravailSimple;
import jee.project.miniprojectjee.models.Utilisateur;

public class PhotocopieImpl extends UnicastRemoteObject implements IPhotocopie {

    private static final long serialVersionUID = 1L;

    private static Vector<Utilisateur> utilisateurs = new Vector<Utilisateur>();
    private static Vector<Centre> centres = new Vector<Centre>();
    private static Vector<Travail> travaux = new Vector<Travail>();
    private static Vector<CaisseJournaliere> caisses = new Vector<CaisseJournaliere>();
    private static long compteurId = 1;

    public PhotocopieImpl() throws RemoteException {
        super();
        if (utilisateurs.isEmpty()) {
            initialiserDonnees();
        }
    }

    private static long nouvelId() {
        return compteurId++;
    }

    // =====================================================================
    //  Données de démonstration
    // =====================================================================
    private void initialiserDonnees() {
        try {
            utilisateurs.add(new SuperAdministrateur(nouvelId(), "Admin", "Super", "admin@photocopie.tn", "70000000",
                    "admin123"));

            creerCentre("MON", "Centre Monastir", "Monastir", "Avenue Habib Bourguiba", "73000001");
            creerCentre("TUN", "Centre Tunis", "Tunis", "Rue de Marseille", "71000002");
            long mon = centres.get(0).getId();
            long tun = centres.get(1).getId();

            creerResponsable(mon, "Ben Ali", "Sami", "resp.monastir@photocopie.tn", "20111111", "resp123");
            creerResponsable(tun, "Trabelsi", "Leila", "resp.tunis@photocopie.tn", "20222222", "resp123");
            creerEmploye(mon, "Jlassi", "Karim", "employe1@photocopie.tn", "50111111", "emp123");
            creerEmploye(tun, "Hamdi", "Nour", "employe2@photocopie.tn", "50222222", "emp123");

            Client ahmed = inscrireClient("Gharbi", "Ahmed", "client1@photocopie.tn", "98111111", "client123");
            Client sarra = inscrireClient("Mejri", "Sarra", "client2@photocopie.tn", "98222222", "client123");
            Employe karim = listerEmployes(mon).get(0);
            // Travail composite (lignes normale + urgente), validé, partiellement payé
            Vector<LigneTravail> lignes = new Vector<LigneTravail>();
            lignes.add(new LigneTravail("Impression A4 recto - 100 pages", 100, 0.100, Priorite.NORMALE));
            lignes.add(new LigneTravail("Reliure du mémoire", 1, 5.000, Priorite.URGENTE));
            Travail t1 = creerTravailComposite(karim.getId(), ahmed.getId(), "Mémoire de fin d'études", lignes, 0, "ESPECES");
            validerTravail(t1.getId(), karim.getId(), new Vector<Double>());
            enregistrerPaiement(t1.getId(), karim.getId(), 0, 5.000, "ESPECES");

            // Travail simple entièrement payé -> terminé, score de fidélité mis à jour
            Travail t2 = creerTravailSimple(karim.getId(), sarra.getId(), "Photocopie de cours", 50, 0.100, 0, "ESPECES");
            validerTravail(t2.getId(), karim.getId(), new Vector<Double>());
            enregistrerPaiement(t2.getId(), karim.getId(), 0, 5.000, "ESPECES");
        } catch (Exception e) {
            System.out.println("Erreur lors de l'initialisation : " + e.getMessage());
        }
    }

    // =====================================================================
    //  Méthodes de recherche internes
    // =====================================================================
    private Utilisateur trouverUtilisateur(long id) throws MetierException {
        for (Utilisateur u : utilisateurs) {
            if (u.getId() == id) {
                return u;
            }
        }
        throw new MetierException("Utilisateur introuvable.");
    }

    private Centre trouverCentre(long id) throws MetierException {
        for (Centre c : centres) {
            if (c.getId() == id) {
                return c;
            }
        }
        throw new MetierException("Centre introuvable.");
    }

    private Travail trouverTravail(long id) throws MetierException {
        for (Travail t : travaux) {
            if (t.getId() == id) {
                return t;
            }
        }
        throw new MetierException("Travail introuvable.");
    }

    private Client trouverClient(long id) throws MetierException {
        Utilisateur u = trouverUtilisateur(id);
        if (!(u instanceof Client)) {
            throw new MetierException("Client introuvable.");
        }
        return (Client) u;
    }

    private Employe trouverEmploye(long id) throws MetierException {
        Utilisateur u = trouverUtilisateur(id);
        if (!(u instanceof Employe)) {
            throw new MetierException("Employé introuvable.");
        }
        return (Employe) u;
    }

    private Responsable trouverResponsable(long id) throws MetierException {
        Utilisateur u = trouverUtilisateur(id);
        if (!(u instanceof Responsable)) {
            throw new MetierException("Responsable introuvable.");
        }
        return (Responsable) u;
    }

    // Vérifie le format de l'e-mail et qu'il n'est pas déjà utilisé (idIgnore = compte en cours de modification)
    // Retourne l'e-mail nettoyé (minuscules)
    private String verifierEmail(String email, long idIgnore) throws MetierException {
        if (vide(email)) {
            throw new MetierException("L'adresse e-mail est obligatoire.");
        }
        String mail = email.trim().toLowerCase();
        if (!mail.matches("^[a-z0-9._%+-]+@[a-z0-9-]+(\\.[a-z0-9-]+)*\\.[a-z]{2,}$")) {
            throw new MetierException("Adresse e-mail invalide (exemple : prenom.nom@exemple.com).");
        }
        Vector<String> autresEmails = new Vector<String>();
        for (Utilisateur u : utilisateurs) {
            if (u.getId() != idIgnore) {
                autresEmails.add(u.getEmail());
            }
        }
        if (autresEmails.contains(mail)) {
            throw new MetierException("Cette adresse e-mail est déjà utilisée.");
        }
        return mail;
    }

    // Vérifie que le numéro de téléphone contient exactement 8 chiffres
    private String verifierTelephone(String telephone) throws MetierException {
        if (vide(telephone)) {
            throw new MetierException("Le numéro de téléphone est obligatoire.");
        }
        String tel = telephone.trim();
        if (!tel.matches("^[0-9]{8}$")) {
            throw new MetierException("Le numéro de téléphone doit contenir exactement 8 chiffres.");
        }
        return tel;
    }

    // Date -> "yyyy-MM-dd"
    private String jour(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    private boolean vide(String s) {
        return s == null || s.trim().isEmpty();
    }

    // Vérifie les champs communs à tous les comptes et retourne l'e-mail nettoyé
    private String verifierCompte(String nom, String prenom, String email, String mdp) throws MetierException {
        if (vide(nom) || vide(prenom)) {
            throw new MetierException("Le nom et le prénom sont obligatoires.");
        }
        String mail = verifierEmail(email, 0);
        if (mdp == null || mdp.length() < 6) {
            throw new MetierException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        return mail;
    }

    private String genererReference(Centre centre) {
        return "TRV-" + centre.getCode() + "-" + String.format("%04d", centre.prochainIdTravail());
    }

    // Règle : un client qui a un travail non soldé ne peut pas en recevoir un nouveau
    private void verifierClientSansImpaye(Client client) throws MetierException {
        for (Travail t : travaux) {
            if (t.getClient().getId() == client.getId() && t.estImpaye()) {
                throw new MetierException("Le client a un travail non soldé (" + t.getReference()
                        + "). Le paiement total est requis avant un nouveau travail.");
            }
        }
    }

    // =====================================================================
    //  Authentification / inscription
    // =====================================================================
    public Utilisateur authentifier(String email, String mdp, String role) throws RemoteException, MetierException {
        if (email == null || mdp == null || role == null) {
            throw new MetierException("E-mail, mot de passe ou rôle incorrect.");
        }
        String mail = email.trim().toLowerCase();
        for (Utilisateur u : utilisateurs) {
            if (u.getEmail().equals(mail) && u.getRole().equals(role) && u.verifMDP(mdp)) {
                if (!u.isActif()) {
                    throw new MetierException("Ce compte est désactivé.");
                }
                return u;
            }
        }
        throw new MetierException("E-mail, mot de passe ou rôle incorrect.");
    }

    public Client inscrireClient(String nom, String prenom, String email, String telephone, String mdp)
            throws RemoteException, MetierException {
        String mail = verifierCompte(nom, prenom, email, mdp);
        String tel = verifierTelephone(telephone);
        Client c = new Client(nouvelId(), nom.trim(), prenom.trim(), mail, tel, mdp);
        utilisateurs.add(c);
        return c;
    }

    // =====================================================================
    //  Super administrateur
    // =====================================================================
    public Vector<Centre> listerCentres() throws RemoteException {
        return new Vector<Centre>(centres);
    }

    public void creerCentre(String code, String nom, String ville, String adresse, String telephone)
            throws RemoteException, MetierException {
        if (vide(code) || vide(nom) || vide(ville)) {
            throw new MetierException("Le code, le nom et la ville sont obligatoires.");
        }
        String codeCentre = code.trim().toUpperCase();
        String tel = verifierTelephone(telephone);
        Centre nouveau = new Centre(nouvelId(), codeCentre, nom.trim(), ville.trim(), adresse, tel);
        if (centres.contains(nouveau)) {
            throw new MetierException("Le code " + codeCentre + " existe déjà.");
        }
        centres.add(nouveau);
    }

    public void modifierCentre(long centreId, String nom, String ville, String adresse, String telephone,
            boolean actif) throws RemoteException, MetierException {
        Centre c = trouverCentre(centreId);
        if (vide(nom) || vide(ville)) {
            throw new MetierException("Le nom et la ville sont obligatoires.");
        }
        String tel = verifierTelephone(telephone);
        c.setNom(nom.trim());
        c.setVille(ville.trim());
        c.setAdresse(adresse);
        c.setTelephone(tel);
        c.setActif(actif);
    }

    public void supprimerCentre(long centreId) throws RemoteException, MetierException {
        Centre c = trouverCentre(centreId);
        for (Utilisateur u : utilisateurs) {
            if (u instanceof Employe && ((Employe) u).getCentre().getId() == centreId) {
                throw new MetierException("Impossible : ce centre a encore des employés.");
            }
            if (u instanceof Responsable && ((Responsable) u).getCentre().getId() == centreId) {
                throw new MetierException("Impossible : supprimez d'abord le responsable de ce centre.");
            }
        }
        for (Travail t : travaux) {
            if (t.getCentre().getId() == centreId) {
                throw new MetierException("Impossible : ce centre a des travaux enregistrés.");
            }
        }
        centres.remove(c);
    }

    public Vector<Responsable> listerResponsables() throws RemoteException {
        Vector<Responsable> resultat = new Vector<Responsable>();
        for (Utilisateur u : utilisateurs) {
            if (u instanceof Responsable) {
                resultat.add((Responsable) u);
            }
        }
        return resultat;
    }

    public void creerResponsable(long centreId, String nom, String prenom, String email, String telephone,
            String mdp) throws RemoteException, MetierException {
        Centre centre = trouverCentre(centreId);
        Vector<Centre> centresAvecResponsable = new Vector<Centre>();
        for (Responsable responsable : listerResponsables()) {
            centresAvecResponsable.add(responsable.getCentre());
        }
        if (centresAvecResponsable.contains(centre)) {
            throw new MetierException("Ce centre a déjà un responsable.");
        }
        String mail = verifierCompte(nom, prenom, email, mdp);
        String tel = verifierTelephone(telephone);
        long id = nouvelId();
        utilisateurs.add(new Responsable(id, nom.trim(), prenom.trim(), mail, tel, mdp, "RESP-" + id, centre));
    }

    public void supprimerResponsable(long responsableId) throws RemoteException, MetierException {
        utilisateurs.remove(trouverResponsable(responsableId));
    }

    public Vector<Utilisateur> listerUtilisateurs() throws RemoteException {
        return new Vector<Utilisateur>(utilisateurs);
    }

    public void changerEtatCompte(long utilisateurId) throws RemoteException, MetierException {
        Utilisateur u = trouverUtilisateur(utilisateurId);
        if (u instanceof SuperAdministrateur) {
            throw new MetierException("Le compte du super administrateur ne peut pas être désactivé.");
        }
        u.setActif(!u.isActif());
    }

    public void modifierCompte(long utilisateurId, String nom, String prenom, String email, String telephone,
            String mdp, long centreId) throws RemoteException, MetierException {
        Utilisateur u = trouverUtilisateur(utilisateurId);
        if (vide(nom) || vide(prenom)) {
            throw new MetierException("Le nom et le prénom sont obligatoires.");
        }
        String mail = verifierEmail(email, utilisateurId);
        String tel = verifierTelephone(telephone);
        boolean nouveauMdp = mdp != null && !mdp.isEmpty();
        if (nouveauMdp && mdp.length() < 6) {
            throw new MetierException("Le mot de passe doit contenir au moins 6 caractères.");
        }

        // changement de centre (responsable ou employé seulement) : on contrôle avant de modifier
        Centre nouveauCentre = null;
        if (centreId > 0 && (u instanceof Responsable || u instanceof Employe)) {
            nouveauCentre = trouverCentre(centreId);
            if (u instanceof Responsable) {
                for (Responsable r : listerResponsables()) {
                    if (r.getId() != u.getId() && r.getCentre().getId() == centreId) {
                        throw new MetierException("Ce centre a déjà un responsable.");
                    }
                }
            }
        }

        u.setNom(nom.trim());
        u.setPrenom(prenom.trim());
        u.setEmail(mail);
        u.setTelephone(tel);
        if (nouveauMdp) {
            u.setMdp(mdp);
        }
        if (nouveauCentre != null) {
            if (u instanceof Responsable) {
                ((Responsable) u).setCentre(nouveauCentre);
            } else {
                ((Employe) u).setCentre(nouveauCentre);
            }
        }
    }

    public Vector<RapportCentre> rapportGlobal() throws RemoteException {
        Vector<RapportCentre> rapport = new Vector<RapportCentre>();
        for (Centre c : centres) {
            int nb = 0;
            int termines = 0;
            int livres = 0;
            double facture = 0;
            double encaisse = 0;
            for (Travail t : travaux) {
                if (t.getCentre().getId() == c.getId() && t.getStatut() != StatutTravail.ANNULE) {
                    nb++;
                    if (t.estTermine()) {
                        termines++;
                    }
                    if (t.getStatut() == StatutTravail.LIVRE) {
                        livres++;
                    }
                    facture = facture + t.getMontantTot();
                    encaisse = encaisse + t.getMontantPaye();
                }
            }
            rapport.add(new RapportCentre(c, nb, termines, livres, facture, encaisse));
        }
        return rapport;
    }

    // =====================================================================
    //  Responsable de centre
    // =====================================================================
    public Vector<Employe> listerEmployes(long centreId) throws RemoteException {
        Vector<Employe> resultat = new Vector<Employe>();
        for (Utilisateur u : utilisateurs) {
            if (u instanceof Employe && ((Employe) u).getCentre().getId() == centreId) {
                resultat.add((Employe) u);
            }
        }
        return resultat;
    }

    public void creerEmploye(long centreId, String nom, String prenom, String email, String telephone, String mdp)
            throws RemoteException, MetierException {
        Centre centre = trouverCentre(centreId);
        String mail = verifierCompte(nom, prenom, email, mdp);
        String tel = verifierTelephone(telephone);
        long id = nouvelId();
        utilisateurs.add(new Employe(id, nom.trim(), prenom.trim(), mail, tel, mdp, "EMP-" + id, centre));
    }

    public void supprimerEmploye(long centreId, long employeId) throws RemoteException, MetierException {
        Employe e = trouverEmploye(employeId);
        if (e.getCentre().getId() != centreId) {
            throw new MetierException("Cet employé n'appartient pas à votre centre.");
        }
        for (Travail t : travaux) {
            if (t.getEmploye() != null && t.getEmploye().getId() == employeId) {
                throw new MetierException("Impossible : cet employé a enregistré des travaux. Désactivez son compte.");
            }
        }
        utilisateurs.remove(e);
    }

    public Vector<Paiement> listerPaiementsCentre(long centreId) throws RemoteException {
        Vector<Paiement> resultat = new Vector<Paiement>();
        for (Travail t : travaux) {
            if (t.getCentre().getId() == centreId) {
                resultat.addAll(t.getPaiements());
            }
        }
        return resultat;
    }

    // Recherche (ou crée) la caisse d'un centre pour un jour donné puis la recalcule
    private CaisseJournaliere trouverCaisse(Centre centre, String jour) throws MetierException {
        CaisseJournaliere caisse = null;
        for (CaisseJournaliere c : caisses) {
            if (c.getCentre().getId() == centre.getId() && jour(c.getDate()).equals(jour)) {
                caisse = c;
            }
        }
        if (caisse == null) {
            Date date;
            try {
                date = new SimpleDateFormat("yyyy-MM-dd").parse(jour);
            } catch (Exception e) {
                throw new MetierException("Date invalide (format attendu : aaaa-mm-jj).");
            }
            caisse = new CaisseJournaliere(centre, date);
            caisses.add(caisse);
        }

        Vector<Paiement> duJour = new Vector<Paiement>();
        double totalTermines = 0;
        for (Travail t : travaux) {
            if (t.getCentre().getId() != centre.getId()) {
                continue;
            }
            for (Paiement p : t.getPaiements()) {
                if (jour(p.getDate()).equals(jour)) {
                    duJour.add(p);
                    if (t.estTermine()) {
                        totalTermines = totalTermines + p.getMontant();
                    }
                }
            }
        }
        caisse.recalculer(duJour, totalTermines);
        return caisse;
    }

    public CaisseJournaliere consulterCaisse(long centreId, String jour) throws RemoteException, MetierException {
        return trouverCaisse(trouverCentre(centreId), jour);
    }

    public void verifierCaisse(long centreId, String jour, long responsableId)
            throws RemoteException, MetierException {
        Responsable r = trouverResponsable(responsableId);
        if (r.getCentre().getId() != centreId) {
            throw new MetierException("Cette caisse n'appartient pas à votre centre.");
        }
        trouverCaisse(trouverCentre(centreId), jour).verifier(r);
    }

    // =====================================================================
    //  Employé
    // =====================================================================
    public Vector<Client> listerClients() throws RemoteException {
        Vector<Client> resultat = new Vector<Client>();
        for (Utilisateur u : utilisateurs) {
            if (u instanceof Client) {
                resultat.add((Client) u);
            }
        }
        return resultat;
    }

    public Travail creerTravailSimple(long employeId, long clientId, String description, int quantite,
            double tarifUnitaire, double prepaiement, String modePrepaiement)
            throws RemoteException, MetierException {
        Employe employe = trouverEmploye(employeId);
        Client client = trouverClient(clientId);
        if (vide(description)) {
            throw new MetierException("La description est obligatoire.");
        }
        if (quantite <= 0 || tarifUnitaire <= 0) {
            throw new MetierException("La quantité et le tarif doivent être supérieurs à 0.");
        }
        verifierClientSansImpaye(client);

        long id = nouvelId();
        Travail t = new TravailSimple(id, genererReference(employe.getCentre()), description.trim(), client,
                employe.getCentre(), employe, quantite, tarifUnitaire);
        enregistrerPrepaiement(t, prepaiement, modePrepaiement);
        travaux.add(t);
        return t;
    }

    public Travail creerTravailComposite(long employeId, long clientId, String description,
            Vector<LigneTravail> lignes, double prepaiement, String modePrepaiement)
            throws RemoteException, MetierException {
        Employe employe = trouverEmploye(employeId);
        Client client = trouverClient(clientId);
        if (vide(description)) {
            throw new MetierException("La description est obligatoire.");
        }
        if (lignes == null || lignes.isEmpty()) {
            throw new MetierException("Un travail composite doit avoir au moins une ligne.");
        }
        for (LigneTravail l : lignes) {
            if (vide(l.getDescription()) || l.getQuantite() <= 0 || l.getTarifUnitaire() <= 0) {
                throw new MetierException("Chaque ligne doit avoir une description, une quantité et un tarif > 0.");
            }
        }
        verifierClientSansImpaye(client);

        long id = nouvelId();
        TravailComposite t = new TravailComposite(id, genererReference(employe.getCentre()),
                description.trim(), client, employe.getCentre(), employe);
        for (LigneTravail l : lignes) {
            t.ajouterLigne(l);
        }
        enregistrerPrepaiement(t, prepaiement, modePrepaiement);
        travaux.add(t);
        return t;
    }

    // Prépaiement optionnel à la création (fait avant d'ajouter le travail : s'il est refusé, rien n'est créé)
    private void enregistrerPrepaiement(Travail t, double montant, String mode) throws MetierException {
        if (montant < 0) {
            throw new MetierException("Le prépaiement ne peut pas être négatif.");
        }
        if (montant > 0) {
            double plafond = Math.round(t.getMontantTot() * 0.5 * 1000.0) / 1000.0;
            if (montant > plafond) {
                throw new MetierException("Le prépaiement ne peut pas dépasser 50% du montant total du travail ("
                        + String.format(java.util.Locale.FRANCE, "%.3f DT", plafond) + ").");
            }
            appliquerPaiement(t, 0, montant, mode);
        }
    }

    // Enregistre un paiement sur un travail et met à jour le score de fidélité si le travail devient terminé
    private void appliquerPaiement(Travail t, int numeroLigne, double montant, String mode)
            throws MetierException {
        ModePaiement modePaiement;
        try {
            modePaiement = ModePaiement.valueOf(mode);
        } catch (Exception e) {
            throw new MetierException("Mode de paiement invalide.");
        }
        boolean etaitTermine = t.estTermine();
        double montantArrondi = Math.round(montant * 1000.0) / 1000.0;
        t.enregistrerPaiement(new Paiement(nouvelId(), t.getCentre().prochainIdPaiement(), t.getCentre().getCode(),
                t.getReference(), t.getClient().getNomComplet(), numeroLigne, montantArrondi, modePaiement));
        if (!etaitTermine && t.estTermine()) {
            t.getClient().getCompte().crediter(t);
        }
    }

    // Vérifie que l'employé travaille dans le centre du travail
    private Travail trouverTravailDeEmploye(long travailId, long employeId) throws MetierException {
        Employe e = trouverEmploye(employeId);
        Travail t = trouverTravail(travailId);
        if (t.getCentre().getId() != e.getCentre().getId()) {
            throw new MetierException("Ce travail n'appartient pas à votre centre.");
        }
        return t;
    }

    // L'employé valide un travail. Pour une demande du client (employe == null), il doit d'abord saisir
    // le prix unitaire : 1 prix pour un travail simple, 1 prix par ligne (dans l'ordre) pour un composite.
    public void validerTravail(long travailId, long employeId, Vector<Double> tarifs)
            throws RemoteException, MetierException {
        Employe employe = trouverEmploye(employeId);
        Travail t = trouverTravailDeEmploye(travailId, employeId);
        if (t.estValide()) {
            throw new MetierException("Ce travail est déjà validé.");
        }
        boolean demandeClient = (t.getEmploye() == null);

        // 1) on vérifie les prix avant de modifier quoi que ce soit
        if (demandeClient) {
            int attendu = 1;
            if (t instanceof TravailComposite) {
                attendu = ((TravailComposite) t).getLignes().size();
            }
            if (tarifs == null || tarifs.size() != attendu) {
                throw new MetierException("Veuillez saisir le prix unitaire de chaque ligne.");
            }
            for (double prix : tarifs) {
                if (prix <= 0) {
                    throw new MetierException("Chaque prix unitaire doit être supérieur à 0.");
                }
            }
        }

        // 2) validation (refusée si le travail est annulé)
        t.valider(employe);

        // 3) on enregistre les prix
        if (demandeClient) {
            if (t instanceof TravailComposite) {
                Vector<LigneTravail> lignes = ((TravailComposite) t).getLignes();
                for (int i = 0; i < lignes.size(); i++) {
                    lignes.get(i).setTarifUnitaire(tarifs.get(i));
                }
            } else {
                ((TravailSimple) t).setTarifUnitaire(tarifs.get(0));
            }
        }
    }

    public void demarrerTravail(long travailId, long employeId) throws RemoteException, MetierException {
        trouverTravailDeEmploye(travailId, employeId).demarrerTraitement();
    }

    public void demarrerLigne(long travailId, int numeroLigne, long employeId)
            throws RemoteException, MetierException {
        Travail t = trouverTravailDeEmploye(travailId, employeId);
        if (!(t instanceof TravailComposite)) {
            throw new MetierException("Ce travail n'a pas de lignes.");
        }
        LigneTravail ligne = ((TravailComposite) t).getLigne(numeroLigne);
        if (ligne == null) {
            throw new MetierException("Ligne introuvable.");
        }
        if (!t.estValide()) {
            throw new MetierException("Le travail doit d'abord être validé par l'employé.");
        }
        ligne.demarrerTraitement();
        // le travail passe aussi "en cours" quand sa première ligne démarre
        if (t.getStatut() == StatutTravail.EN_ATTENTE || t.getStatut() == StatutTravail.PARTIELLEMENT_PAYE) {
            t.demarrerTraitement();
        }
    }

    public Travail enregistrerPaiement(long travailId, long employeId, int numeroLigne, double montant,
            String mode) throws RemoteException, MetierException {
        Travail t = trouverTravailDeEmploye(travailId, employeId);
        appliquerPaiement(t, numeroLigne, montant, mode);
        return t;
    }

    public void livrerTravail(long travailId, long employeId) throws RemoteException, MetierException {
        trouverTravailDeEmploye(travailId, employeId).livrer();
    }

    public void annulerTravailParEmploye(long travailId, long employeId) throws RemoteException, MetierException {
        Travail t = trouverTravailDeEmploye(travailId, employeId);
        t.annulerParEmploye();
    }

    // =====================================================================
    //  Travaux
    // =====================================================================
    public Vector<Travail> listerTravauxCentre(long centreId) throws RemoteException {
        Vector<Travail> resultat = new Vector<Travail>();
        for (Travail t : travaux) {
            if (t.getCentre().getId() == centreId) {
                resultat.add(0, t); // les plus récents en premier
            }
        }
        return resultat;
    }

    public Vector<Travail> listerTravauxClient(long clientId) throws RemoteException {
        Vector<Travail> resultat = new Vector<Travail>();
        for (Travail t : travaux) {
            if (t.getClient().getId() == clientId) {
                resultat.add(0, t);
            }
        }
        return resultat;
    }

    public Travail getTravail(long travailId) throws RemoteException, MetierException {
        return trouverTravail(travailId);
    }

    // =====================================================================
    //  Client
    // =====================================================================
    public Travail demanderTravail(long clientId, long centreId, String description, int quantite)
            throws RemoteException, MetierException {
        Client client = trouverClient(clientId);
        Centre centre = trouverCentre(centreId);
        if (!centre.isActif()) {
            throw new MetierException("Ce centre est actuellement fermé.");
        }
        if (vide(description)) {
            throw new MetierException("La description est obligatoire.");
        }
        if (quantite <= 0) {
            throw new MetierException("La quantité doit être supérieure à 0.");
        }
        verifierClientSansImpaye(client);

        long id = nouvelId();
        Travail t = new TravailSimple(id, genererReference(centre), description.trim(), client, centre, null,
                quantite, 0); // le prix unitaire sera fixé par l'employé à la validation
        travaux.add(t);
        return t;
    }

    // Le client demande un travail composite : il choisit la description, la quantité et la priorité de
    // chaque ligne ; le tarif est fixé par le serveur (tarif par défaut, +50 % pour une ligne urgente)
    public Travail demanderTravailComposite(long clientId, long centreId, String description,
                                            Vector<LigneTravail> lignes) throws RemoteException, MetierException {
        Client client = trouverClient(clientId);
        Centre centre = trouverCentre(centreId);
        if (!centre.isActif()) {
            throw new MetierException("Ce centre est actuellement fermé.");
        }
        if (vide(description)) {
            throw new MetierException("La description est obligatoire.");
        }
        if (lignes == null || lignes.isEmpty()) {
            throw new MetierException("Un travail composite doit avoir au moins une ligne.");
        }
        for (LigneTravail l : lignes) {
            if (vide(l.getDescription()) || l.getQuantite() <= 0 || l.getPriorite() == null) {
                throw new MetierException("Chaque ligne doit avoir une description, une quantité > 0 et une priorité.");
            }
        }
        verifierClientSansImpaye(client);

        long id = nouvelId();
        TravailComposite t = new TravailComposite(id, genererReference(centre), description.trim(), client,
                centre, null);
        for (LigneTravail l : lignes) {
            // le client ne fixe pas les prix : tarif 0 en attendant la validation par l'employé
            t.ajouterLigne(new LigneTravail(l.getDescription().trim(), l.getQuantite(), 0, l.getPriorite()));
        }
        travaux.add(t);
        return t;
    }

    public void annulerTravail(long clientId, long travailId) throws RemoteException, MetierException {
        Travail t = trouverTravail(travailId);
        if (t.getClient().getId() != clientId) {
            throw new MetierException("Ce travail ne vous appartient pas.");
        }
        t.annuler();
    }

    public CompteFidelite consulterFidelite(long clientId) throws RemoteException, MetierException {
        return trouverClient(clientId).getCompte();
    }
}
