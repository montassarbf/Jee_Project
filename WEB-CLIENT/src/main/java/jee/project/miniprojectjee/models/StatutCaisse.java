package jee.project.miniprojectjee.models;

public enum StatutCaisse {
    OUVERTE("Non vérifiée"), VERIFIEE("Vérifiée");

    private final String label;

    StatutCaisse(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
