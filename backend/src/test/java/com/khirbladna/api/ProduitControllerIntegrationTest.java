package com.khirbladna.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProduitControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String basicAuth(String user, String pass) {
        String token = Base64.getEncoder().encodeToString((user + ":" + pass).getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }

    @Test
    void listerProduitsPublicRetourne200() throws Exception {
        mockMvc.perform(get("/api/produits").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(8))))
                .andExpect(jsonPath("$[0].nom", notNullValue()));
    }

    @Test
    void consulterProduitExistantEtInexistant() throws Exception {
        mockMvc.perform(get("/api/produits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)));

        mockMvc.perform(get("/api/produits/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.code", is("RESSOURCE_NON_TROUVEE")));
    }

    @Test
    void endpointsRechercheEtFiltres() throws Exception {
        mockMvc.perform(get("/api/produits/recherche").param("nom", "dattes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/api/produits/region/Gabès"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/api/produits/categorie/DATTES"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categorie", is("DATTES")));

        mockMvc.perform(get("/api/produits/categorie/INCONNUE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void securiteBasicAuthVerifie401Et200() throws Exception {
        String nouveauProduit = """
                {
                  "nom": "Miel de Romarin de Béja",
                  "description": "Miel naturel récolté en montagne.",
                  "categorie": "AUTRE",
                  "prix": 45.00,
                  "unite": "pot 500g",
                  "quantiteDisponible": 12,
                  "region": "Béja",
                  "nomProducteur": "Rucher El Amal",
                  "contactProducteur": "+216 98 111 222",
                  "statut": "PUBLIE"
                }
                """;

        // Sans authentification -> 401
        mockMvc.perform(post("/api/produits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nouveauProduit))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.code", is("NON_AUTORISE")));

        // Mauvais identifiants -> 401
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, basicAuth("producteur", "mauvais_mdp")))
                .andExpect(status().isUnauthorized());

        // Identifiants valides -> 200 sur /api/auth/me
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, basicAuth("producteur", "khirbladna2026")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("producteur")));
    }

    @Test
    void cycleCrudCompletAvecAuth() throws Exception {
        String payloadCreation = """
                {
                  "nom": "Couscous Artisanal de Gabès",
                  "description": "Couscous roulé à la main et séché au soleil.",
                  "categorie": "AUTRE",
                  "prix": 12.50,
                  "unite": "kg",
                  "quantiteDisponible": 25,
                  "region": "Gabès",
                  "nomProducteur": "Coopérative El Menzel",
                  "contactProducteur": "+216 75 222 333",
                  "imageUrl": "",
                  "statut": "PUBLIE"
                }
                """;

        MvcResult creation = mockMvc.perform(post("/api/produits")
                        .header(HttpHeaders.AUTHORIZATION, basicAuth("producteur", "khirbladna2026"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadCreation))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.nom", is("Couscous Artisanal de Gabès")))
                .andReturn();

        JsonNode creeJson = objectMapper.readTree(creation.getResponse().getContentAsString());
        long idCree = creeJson.get("id").asLong();

        // Modification PUT -> 200
        String payloadMaj = """
                {
                  "nom": "Couscous Artisanal de Gabès Premium",
                  "description": "Couscous complet de blé dur roulé à la main.",
                  "categorie": "AUTRE",
                  "prix": 14.00,
                  "unite": "kg",
                  "quantiteDisponible": 10,
                  "region": "Gabès",
                  "nomProducteur": "Coopérative El Menzel",
                  "contactProducteur": "+216 75 222 333",
                  "imageUrl": "",
                  "statut": "PUBLIE"
                }
                """;

        mockMvc.perform(put("/api/produits/" + idCree)
                        .header(HttpHeaders.AUTHORIZATION, basicAuth("producteur", "khirbladna2026"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadMaj))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom", is("Couscous Artisanal de Gabès Premium")))
                .andExpect(jsonPath("$.prix", is(14.00)));

        // Suppression DELETE -> 204
        mockMvc.perform(delete("/api/produits/" + idCree)
                        .header(HttpHeaders.AUTHORIZATION, basicAuth("producteur", "khirbladna2026")))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        // Vérifier disparition -> 404
        mockMvc.perform(get("/api/produits/" + idCree))
                .andExpect(status().isNotFound());
    }

    @Test
    void validationEtRequetesInvalidesRetournent400Et404Et406() throws Exception {
        String auth = basicAuth("producteur", "khirbladna2026");

        // Données invalides (nom vide, prix négatif, quantité négative)
        String invalide = """
                {
                  "nom": "",
                  "categorie": "DATTES",
                  "prix": -5.0,
                  "unite": "kg",
                  "quantiteDisponible": -2,
                  "region": "Kébili",
                  "nomProducteur": "Test",
                  "contactProducteur": "12345678"
                }
                """;
        mockMvc.perform(post("/api/produits")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalide))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("DONNEES_INVALIDES")));

        // JSON mal formé
        mockMvc.perform(post("/api/produits")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"nom\": \"Test\", "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("REQUETE_MAL_FORMEE")));

        // Le producteur de Gabès ne peut pas publier un produit dans une autre région (ex. Kairouan) -> 400
        String mauvaiseRegion = """
                {
                  "nom": "Tapis Test",
                  "categorie": "ARTISANAT",
                  "prix": 150.0,
                  "unite": "pièce",
                  "quantiteDisponible": 3,
                  "region": "Kairouan",
                  "nomProducteur": "Coopérative Oasis de Gabès",
                  "contactProducteur": "+216 75 240 315"
                }
                """;
        mockMvc.perform(post("/api/produits")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mauvaiseRegion))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("PARAMETRE_INVALIDE")));

        // PUT et DELETE sur identifiant inexistant -> 404
        String valide = """
                {
                  "nom": "Produit Test",
                  "categorie": "AUTRE",
                  "prix": 10.0,
                  "unite": "kg",
                  "quantiteDisponible": 5,
                  "region": "Gabès",
                  "nomProducteur": "Prod",
                  "contactProducteur": "+216 20 000 000"
                }
                """;
        mockMvc.perform(put("/api/produits/99999")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valide))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/produits/99999")
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNotFound());

        // Accept: text/xml -> 406 Not Acceptable
        mockMvc.perform(get("/api/produits")
                        .accept(MediaType.TEXT_XML))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void swaggerEtOpenApiAccessiblesSansAuthentification() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title", containsString("Khir Bladna")));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void inscriptionProducteurEtDroitsAdmin() throws Exception {
        String inscription = """
                {
                  "username": "oasis_test",
                  "password": "monpassword123",
                  "nomProducteur": "Domaine Test Gabès",
                  "region": "Gabès",
                  "contactProducteur": "+216 75 123 456"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inscription))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username", is("oasis_test")))
                .andExpect(jsonPath("$.roles[0]", is("ROLE_PRODUCTEUR")));

        // Doublon -> 400
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inscription))
                .andExpect(status().isBadRequest());

        String newProdAuth = basicAuth("oasis_test", "monpassword123");

        // Nouveau producteur voit seulement ses propres produits (0 au départ)
        mockMvc.perform(get("/api/produits/mes-produits")
                        .header(HttpHeaders.AUTHORIZATION, newProdAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Nouveau producteur ne peut pas supprimer le produit #1 appartenant à "producteur" -> 403
        mockMvc.perform(delete("/api/produits/1")
                        .header(HttpHeaders.AUTHORIZATION, newProdAuth))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("ACCES_REFUSE")));

        // Un simple producteur ne peut pas lister tous les comptes -> 403
        mockMvc.perform(get("/api/auth/comptes")
                        .header(HttpHeaders.AUTHORIZATION, newProdAuth))
                .andExpect(status().isForbidden());

        // L'administrateur a uniquement le rôle ROLE_ADMIN (et peut lister tous les comptes / modérer)
        String adminAuth = basicAuth("admin", "admin2026");
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles", hasSize(1)))
                .andExpect(jsonPath("$.roles[0]", is("ROLE_ADMIN")));

        mockMvc.perform(get("/api/auth/comptes")
                        .header(HttpHeaders.AUTHORIZATION, adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));

        mockMvc.perform(get("/api/produits/mes-produits")
                        .header(HttpHeaders.AUTHORIZATION, adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(8))));
    }
}
