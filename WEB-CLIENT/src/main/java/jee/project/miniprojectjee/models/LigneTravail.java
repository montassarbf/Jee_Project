package jee.project.miniprojectjee.models;

import java.io.Serializable;

public class LigneTravail implements Serializable {

    private static final long serialVersionUID = 1L;

    private int numero;
    private String description;
    private int quantite;
    private double tarifUnitaire;
    private Priorite priorite;
    private StatutTravail statut = StatutTravail.EN_ATTENTE;
    private double montantPaye = 0;

    public LigneTravail(String description, int quantite, double tarifUnitaire, Priorite priorite) {
        this.description = description;
        this.quantite = quantite;
        this.tarifUnitaire = tarifUnitaire;
        this.priorite = priorite;
    }

    // Une ligne urgente utilise la tarification urgente (+50 %), sinon la tarification standard
    private StrategieTarification choisirStrategie() {
        if (priorite == Priorite.URGENTE) {
            return new TarificationUrgente(1.5);
        }
        return new TarificationStandard();
    }

    public double getTarifApplique() {
        return arrondir(choisirStrategie().calculerTarifApplique(tarifUnitaire));
    }

    public double calculerMontantTot() {
        return arrondir(quantite * choisirStrategie().calculerTarifApplique(tarifUnitaire));
    }

    public double getMontantTot() {
        return calculerMontantTot();
    }

    public double getSoldeRestant() {
        return arrondir(getMontantTot() - montantPaye);
    }

    public void demarrerTraitement() throws MetierException {
        if (statut != StatutTravail.EN_ATTENTE && statut != StatutTravail.PARTIELLEMENT_PAYE) {
            throw new MetierException("Cette ligne ne peut pas être démarrée (statut : " + statut.getLabel() + ").");
        }
        statut = StatutTravail.EN_COURS;
    }

    public void ajouterPaiement(double montant) {
        montantPaye = arrondir(montantPaye + montant);
        if (getSoldeRestant() <= 0) {
            statut = StatutTravail.ENTIEREMENT_PAYE;
        } else if (statut == StatutTravail.EN_ATTENTE) {
            statut = StatutTravail.PARTIELLEMENT_PAYE;
        }
    }

    public void terminer() {
        montantPaye = getMontantTot();
        statut = StatutTravail.TERMINE;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantite() {
        return quantite;
    }

    public double getTarifUnitaire() {
        return tarifUnitaire;
    }

    public void setTarifUnitaire(double tarifUnitaire) {
        this.tarifUnitaire = tarifUnitaire;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public StatutTravail getStatut() {
        return statut;
    }

    public double getMontantPaye() {
        return montantPaye;
    }

    // Arrondi à 3 décimales (le dinar tunisien a des millimes)
    private static double arrondir(double valeur) {
        return Math.round(valeur * 1000.0) / 1000.0;
    }
}
