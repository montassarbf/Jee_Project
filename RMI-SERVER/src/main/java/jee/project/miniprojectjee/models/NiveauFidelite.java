package jee.project.miniprojectjee.models;

public enum NiveauFidelite {
    BRONZE("Bronze"), ARGENT("Argent"), OR("Or");

    private final String label;

    NiveauFidelite(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
