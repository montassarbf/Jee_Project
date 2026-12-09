package jee.project.miniprojectjee.models;

import java.io.Serializable;
import java.util.Vector;

public class CompteFidelite implements Serializable {

    private static final long serialVersionUID = 1L;

    private int score = 0;
    private Vector<MouvementFidelite> mouvements = new Vector<MouvementFidelite>();

    public int getScore() {
        return score;
    }

    // Niveau calculé à partir du score
    public NiveauFidelite getNiveau() {
        if (score >= 500) {
            return NiveauFidelite.OR;
        }
        if (score >= 100) {
            return NiveauFidelite.ARGENT;
        }
        return NiveauFidelite.BRONZE;
    }

    // 10 points par dinar payé pour un travail terminé
    public void crediter(Travail travail) {
        int points = (int) Math.round(travail.getMontantTot() * 10);
        if (points < 1) {
            points = 1;
        }
        score = score + points;
        mouvements.add(new MouvementFidelite(points, travail.getReference()));
    }

    public Vector<MouvementFidelite> getMouvements() {
        return mouvements;
    }
}
