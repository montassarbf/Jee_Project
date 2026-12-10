package jee.project.miniprojectjee.models;

// Travail sans lignes détaillées : une description générale et un tarif global
public class TravailSimple extends Travail {

    private static final long serialVersionUID = 1L;

    private int quantite;
    private double tarifUnitaire;

    public TravailSimple(long id, String reference, String description, Client client, Centre centre,
            Employe employe, int quantite, double tarifUnitaire) {
        super(id, reference, description, client, centre, employe);
        this.quantite = quantite;
        this.tarifUnitaire = tarifUnitaire;
    }

    protected double calculerMontantTot() {
        return quantite * tarifUnitaire;
    }

    public String getType() {
        return "SIMPLE";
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
}
