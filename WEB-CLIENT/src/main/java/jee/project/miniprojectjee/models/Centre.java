package jee.project.miniprojectjee.models;

import java.io.Serializable;
import java.util.Objects;

public class Centre implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String code;
    private String nom;
    private String ville;
    private String adresse;
    private String telephone;
    private boolean actif = true;
    private long compteurTravail = 0;
    private long compteurPaiement = 0;

    public Centre(long id, String code, String nom, String ville, String adresse, String telephone) {
        this.id = id;
        this.code = code;
        this.nom = nom;
        this.ville = ville;
        this.adresse = adresse;
        this.telephone = telephone;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Centre)) return false;
        return Objects.equals(code, ((Centre) o).code);
    }

    public long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public long prochainIdTravail() {
        return ++compteurTravail;
    }

    public long prochainIdPaiement() {
        return ++compteurPaiement;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
