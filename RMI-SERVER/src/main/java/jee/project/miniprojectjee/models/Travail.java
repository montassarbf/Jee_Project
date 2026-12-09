package jee.project.miniprojectjee.models;

import java.io.Serializable;
import java.util.Date;
import java.util.Vector;

public abstract class Travail implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String reference;
    private String description;
    private Date dateCreation = new Date();
    private StatutTravail statut = StatutTravail.EN_ATTENTE;
    private Date dateValidation;
    private Client client;
    private Centre centre;
    private Employe employe; // null si le travail a été demandé directement par le client
    private Vector<Paiement> paiements = new Vector<Paiement>();

    public Travail(long id, String reference, String description, Client client, Centre centre, Employe employe) {
        this.id = id;
        this.reference = reference;
        this.description = description;
        this.client = client;
        this.centre = centre;
        this.employe = employe;
    }

    // Chaque type de travail calcule son montant total
    protected abstract double calculerMontantTot();

    // Les travaux composites passent leurs lignes à "terminé"
    protected void terminerLignes() {
    }

    // Contrôle propre au type de travail (un travail simple n'a pas de lignes)
    protected void controlerPaiement(Paiement paiement) throws MetierException {
        if (paiement.getNumeroLigne() != 0) {
            throw new MetierException("Ce travail simple n'a pas de lignes.");
        }
    }

    // Répartit le paiement sur une ligne (travail composite seulement)
    protected void affecterPaiement(Paiement paiement) {
    }

    public double getMontantTot() {
        return Outils.arrondir(calculerMontantTot());
    }

    public double getMontantPaye() {
        double total = 0;
        for (Paiement p : paiements) {
            total = total + p.getMontant();
        }
        return Outils.arrondir(total);
    }

    public double getSoldeRestant() {
        return Outils.arrondir(getMontantTot() - getMontantPaye());
    }

    public boolean estTermine() {
        return statut == StatutTravail.TERMINE;
    }

    public boolean estValide() {
        return dateValidation != null;
    }

    // Un travail est "impayé" tant qu'il n'est ni terminé ni annulé
    public boolean estImpaye() {
        return statut != StatutTravail.TERMINE && statut != StatutTravail.ANNULE;
    }

    public void valider(Responsable resp) throws MetierException {
        if (statut == StatutTravail.ANNULE) {
            throw new MetierException("Un travail annulé ne peut pas être validé.");
        }
        if (dateValidation != null) {
            throw new MetierException("Ce travail est déjà validé.");
        }
        dateValidation = new Date();
    }

    public void demarrerTraitement() throws MetierException {
        if (dateValidation == null) {
            throw new MetierException("Le travail doit d'abord être validé par le responsable.");
        }
        if (statut != StatutTravail.EN_ATTENTE && statut != StatutTravail.PARTIELLEMENT_PAYE) {
            throw new MetierException("Ce travail ne peut pas être démarré (statut : " + statut.getLabel() + ").");
        }
        statut = StatutTravail.EN_COURS;
    }

    public void annuler() throws MetierException {
        if (statut != StatutTravail.EN_ATTENTE || getMontantPaye() > 0) {
            throw new MetierException("Seul un travail en attente et sans paiement peut être annulé.");
        }
        statut = StatutTravail.ANNULE;
    }

    // Enregistre un paiement ; si le solde arrive à 0, le travail est automatiquement terminé
    public void enregistrerPaiement(Paiement paiement) throws MetierException {
        if (statut == StatutTravail.ANNULE) {
            throw new MetierException("Ce travail est annulé.");
        }
        if (statut == StatutTravail.TERMINE) {
            throw new MetierException("Ce travail est déjà entièrement payé.");
        }
        if (paiement.getMontant() <= 0) {
            throw new MetierException("Le montant doit être supérieur à 0.");
        }
        if (Outils.arrondir(paiement.getMontant()) > getSoldeRestant()) {
            throw new MetierException("Le montant dépasse le solde restant (" + Outils.dt(getSoldeRestant()) + ").");
        }
        controlerPaiement(paiement);
        paiements.add(paiement);
        affecterPaiement(paiement);
        if (getSoldeRestant() <= 0) {
            statut = StatutTravail.ENTIEREMENT_PAYE;
            terminerLignes();
            statut = StatutTravail.TERMINE;
        } else if (statut == StatutTravail.EN_ATTENTE) {
            statut = StatutTravail.PARTIELLEMENT_PAYE;
        }
    }

    public long getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public String getDescription() {
        return description;
    }

    public Date getDateCreation() {
        return dateCreation;
    }

    public StatutTravail getStatut() {
        return statut;
    }

    public Date getDateValidation() {
        return dateValidation;
    }

    public Client getClient() {
        return client;
    }

    public Centre getCentre() {
        return centre;
    }

    public Employe getEmploye() {
        return employe;
    }

    public Vector<Paiement> getPaiements() {
        return paiements;
    }

    // "SIMPLE" ou "COMPOSITE" (utilisé par les pages JSP)
    public abstract String getType();
}
