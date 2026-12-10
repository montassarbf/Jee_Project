package jee.project.miniprojectjee.services;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Vector;

import jee.project.miniprojectjee.models.CaisseJournaliere;
import jee.project.miniprojectjee.models.Centre;
import jee.project.miniprojectjee.models.Client;
import jee.project.miniprojectjee.models.CompteFidelite;
import jee.project.miniprojectjee.models.Employe;
import jee.project.miniprojectjee.models.LigneTravail;
import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Paiement;
import jee.project.miniprojectjee.models.RapportCentre;
import jee.project.miniprojectjee.models.Responsable;
import jee.project.miniprojectjee.models.Travail;
import jee.project.miniprojectjee.models.Utilisateur;

// Interface distante : toutes les opérations métier du système
public interface IPhotocopie extends Remote {

    // ---------- Authentification / inscription ----------
    Utilisateur authentifier(String email, String mdp, String role) throws RemoteException, MetierException;

    Client inscrireClient(String nom, String prenom, String email, String telephone, String mdp)
            throws RemoteException, MetierException;

    // ---------- Super administrateur ----------
    Vector<Centre> listerCentres() throws RemoteException;

    void creerCentre(String code, String nom, String ville, String adresse, String telephone)
            throws RemoteException, MetierException;

    void modifierCentre(long centreId, String nom, String ville, String adresse, String telephone, boolean actif)
            throws RemoteException, MetierException;

    void supprimerCentre(long centreId) throws RemoteException, MetierException;

    Vector<Responsable> listerResponsables() throws RemoteException;

    void creerResponsable(long centreId, String nom, String prenom, String email, String telephone, String mdp)
            throws RemoteException, MetierException;

    void supprimerResponsable(long responsableId) throws RemoteException, MetierException;

    Vector<Utilisateur> listerUtilisateurs() throws RemoteException;

    void changerEtatCompte(long utilisateurId) throws RemoteException, MetierException;

    // modifie un compte (mdp vide = inchangé ; centreId <= 0 = centre inchangé, utile pour responsable/employé)
    void modifierCompte(long utilisateurId, String nom, String prenom, String email, String telephone, String mdp,
            long centreId) throws RemoteException, MetierException;

    Vector<RapportCentre> rapportGlobal() throws RemoteException;

    // ---------- Responsable de centre ----------
    Vector<Employe> listerEmployes(long centreId) throws RemoteException;

    void creerEmploye(long centreId, String nom, String prenom, String email, String telephone, String mdp)
            throws RemoteException, MetierException;

    void supprimerEmploye(long centreId, long employeId) throws RemoteException, MetierException;

    Vector<Paiement> listerPaiementsCentre(long centreId) throws RemoteException;

    CaisseJournaliere consulterCaisse(long centreId, String jour) throws RemoteException, MetierException;

    void verifierCaisse(long centreId, String jour, long responsableId) throws RemoteException, MetierException;

    // ---------- Employé ----------
    Vector<Client> listerClients() throws RemoteException;

    // prepaiement : montant versé à la création (0 = aucun prépaiement), payé avec le mode indiqué
    Travail creerTravailSimple(long employeId, long clientId, String description, int quantite, double tarifUnitaire,
            double prepaiement, String modePrepaiement) throws RemoteException, MetierException;

    Travail creerTravailComposite(long employeId, long clientId, String description, Vector<LigneTravail> lignes,
            double prepaiement, String modePrepaiement) throws RemoteException, MetierException;

    // remet au client un travail entièrement payé (état « Livré »)
    void livrerTravail(long travailId, long employeId) throws RemoteException, MetierException;

    // annule un travail ; si le client avait déjà payé, un remboursement est enregistré
    void annulerTravailParEmploye(long travailId, long employeId) throws RemoteException, MetierException;

    // tarifs : les prix unitaires saisis par l'employé pour une demande du client
    // (1 prix pour un travail simple, 1 prix par ligne pour un composite) ; vide pour un travail créé par l'employé
    void validerTravail(long travailId, long employeId, Vector<Double> tarifs)
            throws RemoteException, MetierException;

    void demarrerTravail(long travailId, long employeId) throws RemoteException, MetierException;

    void demarrerLigne(long travailId, int numeroLigne, long employeId) throws RemoteException, MetierException;

    // numeroLigne = 0 : paiement sur l'ensemble du travail
    Travail enregistrerPaiement(long travailId, long employeId, int numeroLigne, double montant, String mode)
            throws RemoteException, MetierException;

    // ---------- Travaux (employé, responsable, client) ----------
    Vector<Travail> listerTravauxCentre(long centreId) throws RemoteException;

    Vector<Travail> listerTravauxClient(long clientId) throws RemoteException;

    Travail getTravail(long travailId) throws RemoteException, MetierException;

    // ---------- Client ----------
    Travail demanderTravail(long clientId, long centreId, String description, int quantite)
            throws RemoteException, MetierException;

    Travail demanderTravailComposite(long clientId, long centreId, String description, Vector<LigneTravail> lignes)
            throws RemoteException, MetierException;

    void annulerTravail(long clientId, long travailId) throws RemoteException, MetierException;

    CompteFidelite consulterFidelite(long clientId) throws RemoteException, MetierException;
}
