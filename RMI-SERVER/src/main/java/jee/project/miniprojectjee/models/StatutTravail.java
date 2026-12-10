package jee.project.miniprojectjee.models;

public enum StatutTravail {
    EN_ATTENTE("En attente"),
    EN_COURS("En cours"),
    PARTIELLEMENT_PAYE("Partiellement payé"),
    ENTIEREMENT_PAYE("Entièrement payé"),
    TERMINE("Terminé"),
    LIVRE("Livré"),
    ANNULE("Annulé");

    private final String label;

    StatutTravail(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
