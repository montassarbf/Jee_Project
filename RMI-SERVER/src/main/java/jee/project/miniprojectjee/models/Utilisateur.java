package jee.project.miniprojectjee.models;

import java.io.Serializable;

public abstract class Utilisateur implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String mdp;
    private boolean actif = true;

    public Utilisateur(long id, String nom, String prenom, String email, String telephone, String mdp) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.mdp = mdp;
    }

    // Rôle utilisé par la page de connexion : CLIENT, EMPLOYEE, RESPONSABLE_CENTRE, SUPER_ADMIN
    public abstract String getRole();

    public boolean verifMDP(String mdp) {
        return this.mdp.equals(mdp);
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setMdp(String mdp) {
        this.mdp = mdp;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
