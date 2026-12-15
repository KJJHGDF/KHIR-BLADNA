package com.khirbladna.api.controller;

import com.khirbladna.api.exception.ErrorResponse;
import com.khirbladna.api.model.ProduitLocal;
import com.khirbladna.api.service.ProduitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/produits", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Produits Locaux", description = "Endpoints CRUD et filtres pour les produits du terroir tunisien")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    @GetMapping
    @Operation(summary = "Lister tous les produits locaux", description = "Retourne la liste complète des produits enregistrés dans le catalogue.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    public ResponseEntity<List<ProduitLocal>> listerProduits() {
        return ResponseEntity.ok(produitService.listerTous());
    }

    @GetMapping("/mes-produits")
    @Operation(
            summary = "Lister les produits gérés par l'utilisateur connecté",
            description = "Un producteur voit ses propres produits ; un administrateur voit l'ensemble du catalogue pour modération.",
            security = @SecurityRequirement(name = "basicAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
            @ApiResponse(responseCode = "401", description = "Authentification requise",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<ProduitLocal>> listerMesProduits(Authentication authentication) {
        boolean estAdmin = estAdmin(authentication);
        return ResponseEntity.ok(produitService.listerPourUtilisateur(authentication.getName(), estAdmin));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un produit par identifiant", description = "Retourne les détails complets d'un produit local à partir de son identifiant unique.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit trouvé"),
            @ApiResponse(responseCode = "404", description = "Produit inexistant",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ProduitLocal> consulterProduit(
            @Parameter(description = "Identifiant unique du produit", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(produitService.consulterParId(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Créer un nouveau produit local",
            description = "Ajoute un nouveau produit au catalogue et génère automatiquement son identifiant. Nécessite une authentification HTTP Basic.",
            security = @SecurityRequirement(name = "basicAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produit créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou JSON mal formé",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentification absente ou invalide",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ProduitLocal> creerProduit(
            @Valid @RequestBody ProduitLocal produit,
            Authentication authentication) {
        ProduitLocal cree = produitService.creer(produit, authentication.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cree.getId())
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Modifier un produit existant",
            description = "Met à jour un produit existant (par son producteur propriétaire ou un administrateur). Nécessite HTTP Basic.",
            security = @SecurityRequirement(name = "basicAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit mis à jour avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou JSON mal formé",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentification absente ou invalide",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Action réservée au propriétaire ou à l'administrateur",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Produit inexistant",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ProduitLocal> modifierProduit(
            @Parameter(description = "Identifiant du produit à modifier", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ProduitLocal produit,
            Authentication authentication) {
        return ResponseEntity.ok(
                produitService.modifier(id, produit, authentication.getName(), estAdmin(authentication))
        );
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Supprimer un produit",
            description = "Supprime définitivement un produit du catalogue (par son producteur propriétaire ou un administrateur). Nécessite HTTP Basic.",
            security = @SecurityRequirement(name = "basicAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produit supprimé sans contenu"),
            @ApiResponse(responseCode = "401", description = "Authentification absente ou invalide",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Action réservée au propriétaire ou à l'administrateur",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Produit inexistant",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> supprimerProduit(
            @Parameter(description = "Identifiant du produit à supprimer", example = "1")
            @PathVariable Long id,
            Authentication authentication) {
        produitService.supprimer(id, authentication.getName(), estAdmin(authentication));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/recherche")
    @Operation(summary = "Rechercher des produits par nom", description = "Filtre les produits dont le nom contient le terme recherché (insensible à la casse et aux accents).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Résultats de recherche retournés")
    })
    public ResponseEntity<List<ProduitLocal>> rechercherParNom(
            @Parameter(description = "Terme de recherche sur le nom", example = "dattes")
            @RequestParam(name = "nom", required = false, defaultValue = "") String nom) {
        return ResponseEntity.ok(produitService.rechercherParNom(nom));
    }

    @GetMapping("/region/{region}")
    @Operation(summary = "Filtrer les produits par région", description = "Retourne les produits provenant d'une région ou d'un gouvernorat donné.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produits de la région retournés"),
            @ApiResponse(responseCode = "400", description = "Paramètre région invalide",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<ProduitLocal>> filtrerParRegion(
            @Parameter(description = "Nom de la région ou gouvernorat", example = "Gabès")
            @PathVariable String region) {
        return ResponseEntity.ok(produitService.filtrerParRegion(region));
    }

    @GetMapping("/categorie/{categorie}")
    @Operation(summary = "Filtrer les produits par catégorie", description = "Retourne les produits appartenant à la catégorie spécifiée (DATTES, HUILE_OLIVE, ARTISANAT, AUTRE).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produits de la catégorie retournés"),
            @ApiResponse(responseCode = "400", description = "Catégorie non reconnue",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<ProduitLocal>> filtrerParCategorie(
            @Parameter(description = "Catégorie autorisée", example = "DATTES")
            @PathVariable String categorie) {
        return ResponseEntity.ok(produitService.filtrerParCategorie(categorie));
    }

    private boolean estAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
