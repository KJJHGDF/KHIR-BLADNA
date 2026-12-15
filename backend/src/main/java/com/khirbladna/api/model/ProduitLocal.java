package com.khirbladna.api.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Représente un produit local tunisien proposé par un producteur ou artisan")
public class ProduitLocal {

    @Schema(description = "Identifiant unique généré côté serveur", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Le nom du produit est obligatoire")
    @Size(max = 120, message = "Le nom du produit ne doit pas dépasser 120 caractères")
    @Schema(description = "Nom du produit local", example = "Dattes Deglet Nour de Kébili", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nom;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    @Schema(description = "Description détaillée du produit et de son savoir-faire", example = "Dattes Deglet Nour récoltées à maturité dans les oasis de Kébili, triées à la main.")
    private String description;

    @NotNull(message = "La catégorie du produit est obligatoire")
    @Schema(description = "Catégorie du produit (DATTES, HUILE_OLIVE, ARTISANAT, AUTRE)", example = "DATTES", requiredMode = Schema.RequiredMode.REQUIRED)
    private CategorieProduit categorie;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = true, message = "Le prix doit être positif ou nul")
    @Schema(description = "Prix unitaire en Dinars Tunisiens (TND)", example = "18.50", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal prix;

    @NotBlank(message = "L'unité de vente est obligatoire")
    @Size(max = 40, message = "L'unité ne doit pas dépasser 40 caractères")
    @Schema(description = "Unité de conditionnement ou de mesure", example = "kg", requiredMode = Schema.RequiredMode.REQUIRED)
    private String unite;

    @NotNull(message = "La quantité disponible est obligatoire")
    @Min(value = 0, message = "La quantité disponible doit être positive ou nulle")
    @Schema(description = "Stock disponible auprès du producteur", example = "45", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantiteDisponible;

    @NotBlank(message = "La région d'origine est obligatoire")
    @Size(max = 80, message = "La région ne doit pas dépasser 80 caractères")
    @Schema(description = "Région ou gouvernorat d'origine", example = "Kébili", requiredMode = Schema.RequiredMode.REQUIRED)
    private String region;

    @NotBlank(message = "Le nom du producteur est obligatoire")
    @Size(max = 100, message = "Le nom du producteur ne doit pas dépasser 100 caractères")
    @Schema(description = "Nom du producteur, agriculteur ou artisan", example = "Coopérative Oasis El Jemna", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nomProducteur;

    @NotBlank(message = "Le contact du producteur est obligatoire")
    @Size(max = 150, message = "Le contact ne doit pas dépasser 150 caractères")
    @Schema(description = "Numéro de téléphone ou lien de contact du producteur", example = "+216 75 490 120", requiredMode = Schema.RequiredMode.REQUIRED)
    private String contactProducteur;

    @Size(max = 500, message = "L'URL de l'image ne doit pas dépasser 500 caractères")
    @Schema(description = "URL ou chemin vers l'image du produit (facultatif)", example = "/images/deglet-nour.png")
    private String imageUrl;

    @Schema(description = "Statut de l'annonce (PUBLIE ou INDISPONIBLE)", example = "PUBLIE")
    private StatutProduit statut;

    @Schema(description = "Identifiant du compte propriétaire de l'annonce", example = "producteur", accessMode = Schema.AccessMode.READ_ONLY)
    private String proprietaire;

    public ProduitLocal() {
    }

    public ProduitLocal(Long id, String nom, String description, CategorieProduit categorie,
                        BigDecimal prix, String unite, Integer quantiteDisponible, String region,
                        String nomProducteur, String contactProducteur, String imageUrl, StatutProduit statut) {
        this(id, nom, description, categorie, prix, unite, quantiteDisponible, region,
                nomProducteur, contactProducteur, imageUrl, statut, "producteur");
    }

    public ProduitLocal(Long id, String nom, String description, CategorieProduit categorie,
                        BigDecimal prix, String unite, Integer quantiteDisponible, String region,
                        String nomProducteur, String contactProducteur, String imageUrl,
                        StatutProduit statut, String proprietaire) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.categorie = categorie;
        this.prix = prix;
        this.unite = unite;
        this.quantiteDisponible = quantiteDisponible;
        this.region = region;
        this.nomProducteur = nomProducteur;
        this.contactProducteur = contactProducteur;
        this.imageUrl = imageUrl;
        this.statut = statut;
        this.proprietaire = proprietaire;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CategorieProduit getCategorie() {
        return categorie;
    }

    public void setCategorie(CategorieProduit categorie) {
        this.categorie = categorie;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public String getUnite() {
        return unite;
    }

    public void setUnite(String unite) {
        this.unite = unite;
    }

    public Integer getQuantiteDisponible() {
        return quantiteDisponible;
    }

    public void setQuantiteDisponible(Integer quantiteDisponible) {
        this.quantiteDisponible = quantiteDisponible;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getNomProducteur() {
        return nomProducteur;
    }

    public void setNomProducteur(String nomProducteur) {
        this.nomProducteur = nomProducteur;
    }

    public String getContactProducteur() {
        return contactProducteur;
    }

    public void setContactProducteur(String contactProducteur) {
        this.contactProducteur = contactProducteur;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public StatutProduit getStatut() {
        return statut;
    }

    public void setStatut(StatutProduit statut) {
        this.statut = statut;
    }

    public String getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(String proprietaire) {
        this.proprietaire = proprietaire;
    }
}
