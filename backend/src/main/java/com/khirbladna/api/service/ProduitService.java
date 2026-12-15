package com.khirbladna.api.service;

import com.khirbladna.api.exception.ResourceNotFoundException;
import com.khirbladna.api.model.CategorieProduit;
import com.khirbladna.api.model.ProduitLocal;
import com.khirbladna.api.model.StatutProduit;
import com.khirbladna.api.repository.ProduitRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProduitService {

    private final ProduitRepository produitRepository;

    public ProduitService(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    public List<ProduitLocal> listerTous() {
        return produitRepository.findAll();
    }

    public List<ProduitLocal> listerPourUtilisateur(String username, boolean estAdmin) {
        if (estAdmin) {
            return produitRepository.findAll();
        }
        return produitRepository.findAll().stream()
                .filter(p -> username.equals(p.getProprietaire()))
                .collect(Collectors.toList());
    }

    public ProduitLocal consulterParId(Long id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable avec l'identifiant : " + id));
    }

    public ProduitLocal creer(ProduitLocal produit, String proprietaire) {
        produit.setId(null);
        produit.setProprietaire(proprietaire != null ? proprietaire : "producteur");
        if (produit.getStatut() == null) {
            produit.setStatut(StatutProduit.PUBLIE);
        }
        return produitRepository.save(produit);
    }

    public ProduitLocal modifier(Long id, ProduitLocal donnees, String utilisateur, boolean estAdmin) {
        ProduitLocal existant = consulterParId(id);
        verifierDroits(existant, utilisateur, estAdmin);

        existant.setNom(donnees.getNom());
        existant.setDescription(donnees.getDescription());
        existant.setCategorie(donnees.getCategorie());
        existant.setPrix(donnees.getPrix());
        existant.setUnite(donnees.getUnite());
        existant.setQuantiteDisponible(donnees.getQuantiteDisponible());
        existant.setRegion(donnees.getRegion());
        existant.setNomProducteur(donnees.getNomProducteur());
        existant.setContactProducteur(donnees.getContactProducteur());
        existant.setImageUrl(donnees.getImageUrl());
        existant.setStatut(donnees.getStatut() != null ? donnees.getStatut() : existant.getStatut());
        return produitRepository.save(existant);
    }

    public void supprimer(Long id, String utilisateur, boolean estAdmin) {
        ProduitLocal existant = consulterParId(id);
        verifierDroits(existant, utilisateur, estAdmin);
        produitRepository.deleteById(id);
    }

    private void verifierDroits(ProduitLocal produit, String utilisateur, boolean estAdmin) {
        if (estAdmin) {
            return;
        }
        if (produit.getProprietaire() != null && !produit.getProprietaire().equals(utilisateur)) {
            throw new AccessDeniedException(
                    "Vous ne pouvez modifier ou supprimer que vos propres produits."
            );
        }
    }

    public List<ProduitLocal> rechercherParNom(String nom) {
        if (nom == null || nom.isBlank()) {
            return produitRepository.findAll();
        }
        return produitRepository.findByNomContainingIgnoreCase(nom);
    }

    public List<ProduitLocal> filtrerParRegion(String region) {
        if (region == null || region.isBlank()) {
            throw new IllegalArgumentException("La région ne peut pas être vide.");
        }
        return produitRepository.findByRegionIgnoreCase(region);
    }

    public List<ProduitLocal> filtrerParCategorie(String categorie) {
        if (categorie == null || categorie.isBlank()) {
            throw new IllegalArgumentException("La catégorie ne peut pas être vide.");
        }
        try {
            CategorieProduit enumCategorie = CategorieProduit.valueOf(categorie.trim().toUpperCase());
            return produitRepository.findByCategorie(enumCategorie);
        } catch (IllegalArgumentException ex) {
            String valides = Arrays.stream(CategorieProduit.values())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException(
                    "Catégorie invalide : '" + categorie + "'. Valeurs autorisées : " + valides
            );
        }
    }
}
