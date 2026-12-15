package com.khirbladna.api.controller;

import com.khirbladna.api.exception.ErrorResponse;
import com.khirbladna.api.model.CompteProducteur;
import com.khirbladna.api.model.InscriptionRequest;
import com.khirbladna.api.service.CompteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentification & Comptes", description = "Inscription producteur, vérification de session HTTP Basic et supervision administrateur")
public class AuthController {

    private final CompteService compteService;

    public AuthController(CompteService compteService) {
        this.compteService = compteService;
    }

    @GetMapping("/me")
    @Operation(
            summary = "Vérifier l'utilisateur authentifié",
            description = "Retourne le profil et les rôles de l'utilisateur authentifié via HTTP Basic.",
            security = @SecurityRequirement(name = "basicAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Session valide"),
            @ApiResponse(responseCode = "401", description = "Identifiants absents ou incorrects",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CompteProducteur> utilisateurCourant(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return ResponseEntity.ok(compteService.consulterProfil(authentication.getName(), roles));
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Créer un nouveau compte producteur",
            description = "Inscrit un nouveau producteur en mémoire avec le rôle PRODUCTEUR."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Compte producteur créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà pris",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CompteProducteur> inscrire(@Valid @RequestBody InscriptionRequest request) {
        CompteProducteur cree = compteService.inscrireProducteur(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping("/comptes")
    @Operation(
            summary = "Lister tous les comptes inscrits (Administrateur)",
            description = "Endpoint réservé au rôle ADMIN pour superviser les producteurs inscrits sur la plateforme.",
            security = @SecurityRequirement(name = "basicAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des comptes récupérée"),
            @ApiResponse(responseCode = "401", description = "Authentification requise",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Rôle ADMIN requis",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<CompteProducteur>> listerComptes() {
        return ResponseEntity.ok(compteService.listerTousLesComptes());
    }
}
