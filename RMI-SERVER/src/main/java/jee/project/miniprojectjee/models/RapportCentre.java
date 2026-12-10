package jee.project.miniprojectjee.models;

import java.io.Serializable;

// Ligne du rapport consolidé du super administrateur
public class RapportCentre implements Serializable {

    private static final long serialVersionUID = 1L;

    private Centre centre;
    private int nbTravaux;
    private int nbTermines;
    private int nbLivres;
    private double totalFacture;
    private double totalEncaisse;

    public RapportCentre(Centre centre, int nbTravaux, int nbTermines, int nbLivres, double totalFacture,
            double totalEncaisse) {
        this.centre = centre;
        this.nbTravaux = nbTravaux;
        this.nbTermines = nbTermines;
        this.nbLivres = nbLivres;
        this.totalFacture = arrondir(totalFacture);
        this.totalEncaisse = arrondir(totalEncaisse);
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

    public int getNbLivres() {
        return nbLivres;
    }

    public double getTotalFacture() {
        return totalFacture;
    }

    public double getTotalEncaisse() {
        return totalEncaisse;
    }

    public double getResteAEncaisser() {
        return arrondir(totalFacture - totalEncaisse);
    }

    // Arrondi à 3 décimales (le dinar tunisien a des millimes)
    private static double arrondir(double valeur) {
        return Math.round(valeur * 1000.0) / 1000.0;
    }
}
