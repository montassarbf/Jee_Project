package jee.project.miniprojectjee.models;

import java.io.Serializable;

public class TarificationStandard implements StrategieTarification, Serializable {

    private static final long serialVersionUID = 1L;

    public double calculerTarifApplique(double tarifUnitaire) {
        return tarifUnitaire;
    }
}
