package jee.project.miniprojectjee.models;

public enum ModePaiement {
    ESPECES("Espèces"), CARTE("Carte"), CHEQUE("Chèque");

    private final String label;

    ModePaiement(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
