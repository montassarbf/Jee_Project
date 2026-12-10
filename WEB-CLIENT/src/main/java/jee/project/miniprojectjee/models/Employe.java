package jee.project.miniprojectjee.models;

import java.util.Date;

public class Employe extends Utilisateur {

    private static final long serialVersionUID = 1L;

    private String matricule;
    private Date dateEmbauche = new Date();
    private Centre centre;

    public Employe(long id, String nom, String prenom, String email, String telephone, String mdp,
            String matricule, Centre centre) {
        super(id, nom, prenom, email, telephone, mdp);
        this.matricule = matricule;
        this.centre = centre;
    }

    public String getRole() {
        return "EMPLOYEE";
    }

    public String getMatricule() {
        return matricule;
    }

    public Date getDateEmbauche() {
        return dateEmbauche;
    }

    public void setCentre(Centre centre) {
        this.centre = centre;
    }

    public Centre getCentre() {
        return centre;
    }
}
