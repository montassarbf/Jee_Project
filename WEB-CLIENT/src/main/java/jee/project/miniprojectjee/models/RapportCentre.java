package jee.project.miniprojectjee.models;

import java.io.Serializable;

// Ligne du rapport consolidé du super administrateur
public class RapportCentre implements Serializable {

    private static final long serialVersionUID = 1L;

    private Centre centre;
    private int nbTravaux;
    private int nbTermines;
    private double totalFacture;
    private double totalEncaisse;

    public RapportCentre(Centre centre, int nbTravaux, int nbTermines, double totalFacture, double totalEncaisse) {
        this.centre = centre;
        this.nbTravaux = nbTravaux;
        this.nbTermines = nbTermines;
        this.totalFacture = Outils.arrondir(totalFacture);
        this.totalEncaisse = Outils.arrondir(totalEncaisse);
    }

    public Centre getCentre() {
        return centre;
    }

    public int getNbTravaux() {
        return nbTravaux;
    }

    public int getNbTermines() {
        return nbTermines;
    }

    public double getTotalFacture() {
        return totalFacture;
    }

    public double getTotalEncaisse() {
        return totalEncaisse;
    }

    public double getResteAEncaisser() {
        return Outils.arrondir(totalFacture - totalEncaisse);
    }
}
