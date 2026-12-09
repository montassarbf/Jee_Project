package jee.project.miniprojectjee.models;

// Exception métier envoyée au client (servlet) à travers RMI
public class MetierException extends Exception {

    private static final long serialVersionUID = 1L;

    public MetierException(String message) {
        super(message);
    }
}
