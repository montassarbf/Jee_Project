package jee.project.miniprojectjee.models;

public class Client extends Utilisateur {

    private static final long serialVersionUID = 1L;

    private CompteFidelite compte = new CompteFidelite();

    public Client(long id, String nom, String prenom, String email, String telephone, String mdp) {
        super(id, nom, prenom, email, telephone, mdp);
    }

    public String getRole() {
        return "CLIENT";
    }

    public CompteFidelite getCompte() {
        return compte;
    }
}
