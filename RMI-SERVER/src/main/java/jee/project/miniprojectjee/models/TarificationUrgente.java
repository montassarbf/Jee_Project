package jee.project.miniprojectjee.models;

import java.io.Serializable;

public class TarificationUrgente implements StrategieTarification, Serializable {

    private static final long serialVersionUID = 1L;

    private double coefficientMajoration;

    public TarificationUrgente(double coefficientMajoration) {
        this.coefficientMajoration = coefficientMajoration;
    }

    public double calculerTarifApplique(double tarifUnitaire) {
        return tarifUnitaire * coefficientMajoration;
    }
}
