package jee.project.miniprojectjee.models;

import java.io.Serializable;
import java.util.Date;

public class MouvementFidelite implements Serializable {

    private static final long serialVersionUID = 1L;

    private int points;
    private Date dateMvt = new Date();
    private String referenceTravail;

    public MouvementFidelite(int points, String referenceTravail) {
        this.points = points;
        this.referenceTravail = referenceTravail;
    }

    public int getPoints() {
        return points;
    }

    public Date getDateMvt() {
        return dateMvt;
    }

    public String getReferenceTravail() {
        return referenceTravail;
    }
}
