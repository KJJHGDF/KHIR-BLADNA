package com.khirbladna.api.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Données d'inscription d'un nouveau compte producteur")
public class InscriptionRequest {

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 40, message = "Le nom d'utilisateur doit contenir entre 3 et 40 caractères")
    @Schema(description = "Identifiant unique de connexion", example = "oasis_ali")
    private String username;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, max = 100, message = "Le mot de passe doit contenir au moins 6 caractères")
    @Schema(description = "Mot de passe du producteur (minimum 6 caractères)", example = "secret2026")
    private String password;

    @NotBlank(message = "Le nom du producteur ou de la coopérative est obligatoire")
    @Size(max = 100, message = "Le nom du producteur ne doit pas dépasser 100 caractères")
    @Schema(description = "Nom affiché sur les fiches produits", example = "Ferme Oasis El Hamma")
    private String nomProducteur;

    @NotBlank(message = "La région est obligatoire")
    @Size(max = 80, message = "La région ne doit pas dépasser 80 caractères")
    @Schema(description = "Gouvernorat ou région", example = "Gabès")
    private String region;

    @NotBlank(message = "Le contact du producteur est obligatoire")
    @Size(max = 150, message = "Le contact ne doit pas dépasser 150 caractères")
    @Schema(description = "Numéro de téléphone ou lien de contact", example = "+216 75 330 450")
    private String contactProducteur;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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
}
