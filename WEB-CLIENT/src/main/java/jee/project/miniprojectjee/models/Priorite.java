package jee.project.miniprojectjee.models;

public enum Priorite {
    NORMALE("Normale"), URGENTE("Urgente");

    private final String label;

    Priorite(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
