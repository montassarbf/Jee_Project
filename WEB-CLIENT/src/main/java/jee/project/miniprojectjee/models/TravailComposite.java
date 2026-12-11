package jee.project.miniprojectjee.models;

import java.util.Vector;

// Travail composé de plusieurs lignes (chaque ligne a sa priorité et son tarif)
public class TravailComposite extends Travail {

    private static final long serialVersionUID = 1L;

    private Vector<LigneTravail> lignes = new Vector<LigneTravail>();

    public TravailComposite(long id, String reference, String description, Client client, Centre centre,
            Employe employe) {
        super(id, reference, description, client, centre, employe);
    }

    public void ajouterLigne(LigneTravail ligne) {
        ligne.setNumero(lignes.size() + 1);
        lignes.add(ligne);
    }

    public void retirerLigne(LigneTravail ligne) {
        lignes.remove(ligne);
        // on renumérote les lignes restantes
        for (int i = 0; i < lignes.size(); i++) {
            lignes.get(i).setNumero(i + 1);
        }
    }

    public LigneTravail getLigne(int numero) {
        for (LigneTravail l : lignes) {
            if (l.getNumero() == numero) {
                return l;
            }
        }
        return null;
    }

    protected double calculerMontantTot() {
        double total = 0;
        for (LigneTravail l : lignes) {
            total = total + l.getMontantTot();
        }
        return total;
    }

    protected void controlerPaiement(Paiement paiement) throws MetierException {
        if (paiement.getNumeroLigne() == 0) {
            return; // paiement sur l'ensemble du travail
        }
        LigneTravail ligne = getLigne(paiement.getNumeroLigne());
        if (ligne == null) {
            throw new MetierException("Ligne introuvable.");
        }
        if (arrondir(paiement.getMontant()) > ligne.getSoldeRestant()) {
            throw new MetierException("Le montant dépasse le solde de la ligne (" + String.format(java.util.Locale.FRANCE, "%.3f DT", ligne.getSoldeRestant()) + ").");
        }
    }

    protected void affecterPaiement(Paiement paiement) {
        if (paiement.getNumeroLigne() != 0) {
            getLigne(paiement.getNumeroLigne()).ajouterPaiement(paiement.getMontant());
            return;
        }
        double restant = paiement.getMontant();
        for (LigneTravail ligne : lignes) {
            double solde = ligne.getSoldeRestant();
            if (solde <= 0) {
                continue;
            }
            double montantLigne = Math.min(restant, solde);
            ligne.ajouterPaiement(montantLigne);
            restant = arrondir(restant - montantLigne);
            if (restant <= 0) {
                break;
            }
        }
    }

    protected void terminerLignes() {
        for (LigneTravail l : lignes) {
            l.terminer();
        }
    }

    public Vector<LigneTravail> getLignes() {
        return lignes;
    }

    // Lignes urgentes d'abord (elles sont traitées en priorité)
    public Vector<LigneTravail> getLignesParPriorite() {
        Vector<LigneTravail> resultat = new Vector<LigneTravail>();
        for (LigneTravail l : lignes) {
            if (l.getPriorite() == Priorite.URGENTE) {
                resultat.add(l);
            }
        }
        for (LigneTravail l : lignes) {
            if (l.getPriorite() != Priorite.URGENTE) {
                resultat.add(l);
            }
        }
        return resultat;
    }

    public String getType() {
        return "COMPOSITE";
    }
}
