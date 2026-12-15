package com.khirbladna.api.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Profil d'un compte utilisateur Khir Bladna")
public class CompteProducteur {

    private String username;
    private String nomProducteur;
    private String region;
    private String contactProducteur;
    private List<String> roles;

    public CompteProducteur() {
    }

    public CompteProducteur(String username, String nomProducteur, String region, String contactProducteur, List<String> roles) {
        this.username = username;
        this.nomProducteur = nomProducteur;
        this.region = region;
        this.contactProducteur = contactProducteur;
        this.roles = roles;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNomProducteur() {
        return nomProducteur;
    }

    public void setNomProducteur(String nomProducteur) {
        this.nomProducteur = nomProducteur;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getContactProducteur() {
        return contactProducteur;
    }

    public void setContactProducteur(String contactProducteur) {
        this.contactProducteur = contactProducteur;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
