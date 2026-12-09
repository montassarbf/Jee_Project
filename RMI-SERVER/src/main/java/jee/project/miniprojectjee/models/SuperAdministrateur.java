package jee.project.miniprojectjee.models;

public class SuperAdministrateur extends Utilisateur {

    private static final long serialVersionUID = 1L;

    public SuperAdministrateur(long id, String nom, String prenom, String email, String telephone, String mdp) {
        super(id, nom, prenom, email, telephone, mdp);
    }

    public String getRole() {
        return "SUPER_ADMIN";
    }
}
