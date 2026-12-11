package jee.project.miniprojectjee.models;

import java.io.Serializable;
import java.util.Date;

public class Paiement implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String reference;
    private String referenceTravail;
    private String nomClient;
    private int numeroLigne; // 0 = paiement sur l'ensemble du travail
    private double montant;
    private ModePaiement mode;
    private Date date = new Date();

    public Paiement(long id, long numeroSequenceCentre, String codeCentre, String referenceTravail, String nomClient,
            int numeroLigne, double montant, ModePaiement mode) {
        this.id = id;
        this.reference = (montant < 0 ? "REM-" : "PAY-") + codeCentre + "-"
                + String.format("%04d", numeroSequenceCentre);
        this.nomClient = nomClient;
        this.referenceTravail = referenceTravail;
        this.numeroLigne = numeroLigne;
        this.montant = montant;
        this.mode = mode;
    }

    public long getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public String getReferenceTravail() {
        return referenceTravail;
    }

    public String getNomClient() {
        return nomClient;
    }

    // Un montant négatif correspond à un remboursement.
    public boolean estRemboursement() {
        return montant < 0;
    }

    public int getNumeroLigne() {
        return numeroLigne;
    }

    public double getMontant() {
        return montant;
    }

    public ModePaiement getMode() {
        return mode;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
