package jee.project.miniprojectjee.models;

import java.io.Serializable;
import java.util.Date;
import java.util.Vector;

public class CaisseJournaliere implements Serializable {

    private static final long serialVersionUID = 1L;

    private Centre centre;
    private Date date;
    private StatutCaisse statut = StatutCaisse.OUVERTE;
    private Date dateVerification;
    private double montantVerifie;
    private double totalEncaisse;
    private double totalTravauxTermines;
    private Vector<Paiement> paiements = new Vector<Paiement>();

    public CaisseJournaliere(Centre centre, Date date) {
        this.centre = centre;
        this.date = date;
    }

    // Recalcule la caisse à partir des paiements du jour
    public void recalculer(Vector<Paiement> paiementsDuJour, double totalTravauxTermines) {
        this.paiements = paiementsDuJour;
        this.totalTravauxTermines = arrondir(totalTravauxTermines);
        double total = 0;
        for (Paiement p : paiementsDuJour) {
            total = total + p.getMontant();
        }
        this.totalEncaisse = arrondir(total);
        // si de nouveaux paiements arrivent après la vérification, la caisse redevient "non vérifiée"
        if (statut == StatutCaisse.VERIFIEE && Math.abs(totalEncaisse - montantVerifie) > 0.0005) {
            statut = StatutCaisse.OUVERTE;
        }
    }

    public void verifier(Responsable resp) {
        statut = StatutCaisse.VERIFIEE;
        dateVerification = new Date();
        montantVerifie = totalEncaisse;
    }

    public Centre getCentre() {
        return centre;
    }

    public Date getDate() {
        return date;
    }

    public StatutCaisse getStatut() {
        return statut;
    }

    public Date getDateVerification() {
        return dateVerification;
    }

    public double getTotalEncaisse() {
        return totalEncaisse;
    }

    public double getTotalTravauxTermines() {
        return totalTravauxTermines;
    }

    public int getNombrePaiements() {
        return paiements.size();
    }

    public Vector<Paiement> getPaiements() {
        return paiements;
    }

    // Arrondi à 3 décimales (le dinar tunisien a des millimes)
    private static double arrondir(double valeur) {
        return Math.round(valeur * 1000.0) / 1000.0;
    }
}
