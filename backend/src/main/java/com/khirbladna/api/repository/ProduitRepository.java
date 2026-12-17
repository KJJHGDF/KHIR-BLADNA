package com.khirbladna.api.repository;

import com.khirbladna.api.model.CategorieProduit;
import com.khirbladna.api.model.ProduitLocal;
import com.khirbladna.api.model.StatutProduit;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ProduitRepository {

    private final Map<Long, ProduitLocal> stockage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @PostConstruct
    public void initialiserDonnees() {
        // --- Producteur : producteur (Gabès) ---
        creerAvecId(new ProduitLocal(
                null,
                "Huile d'Olive Vierge Extra de Matmata",
                "Huile d'olive première pression à froid issue des oliveraies en terrasses de Matmata (gouvernorat de Gabès). Arôme fruité intense et faible acidité.",
                CategorieProduit.HUILE_OLIVE,
                new BigDecimal("32.00"),
                "litre",
                28,
                "Gabès",
                "Coopérative Oasis de Gabès",
                "+216 75 240 315",
                "/images/huile-olive-matmata.png",
                StatutProduit.PUBLIE,
                "producteur"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Henné Naturel de l'Oasis de Gabès",
                "Feuilles de henné pur séchées à l'ombre puis moulues finement selon la tradition des oasis maritimes de Chenini Gabès. Qualité cosmétique 100 % pure.",
                CategorieProduit.AUTRE,
                new BigDecimal("14.00"),
                "sachet 500g",
                60,
                "Gabès",
                "Coopérative Oasis de Gabès",
                "+216 75 240 315",
                "/images/henne-gabes.png",
                StatutProduit.PUBLIE,
                "producteur"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Grenades Rouges de l'Oasis de Gabès",
                "Grenades juteuses et sucrées cultivées sous les palmiers de Chenini et Kettana (Gabès). Récolte fraîche triée à la main.",
                CategorieProduit.AUTRE,
                new BigDecimal("7.50"),
                "kg",
                75,
                "Gabès",
                "Coopérative Oasis de Gabès",
                "+216 75 240 315",
                "/images/grenades-gabes.png",
                StatutProduit.PUBLIE,
                "producteur"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Huile d'Olive Bio Récolte Précoce de Zarat",
                "Cuvée limitée pressée en début de saison à Zarat (gouvernorat de Gabès). Stock épuisé jusqu'à la prochaine récolte.",
                CategorieProduit.HUILE_OLIVE,
                new BigDecimal("36.00"),
                "bouteille 750ml",
                0,
                "Gabès",
                "Coopérative Oasis de Gabès",
                "+216 75 240 315",
                "/images/huile-zarat.png",
                StatutProduit.INDISPONIBLE,
                "producteur"
        ));

        // --- Producteur : oasis_kebili (Kébili) ---
        creerAvecId(new ProduitLocal(
                null,
                "Dattes Deglet Nour de Kébili",
                "Dattes Deglet Nour dorées et translucides récoltées à la main dans l'oasis de Jemna à Kébili. Réputées pour leur goût de miel subtil.",
                CategorieProduit.DATTES,
                new BigDecimal("18.50"),
                "kg",
                45,
                "Kébili",
                "Coopérative Oasis El Jemna",
                "+216 75 490 120",
                "/images/deglet-nour.png",
                StatutProduit.PUBLIE,
                "oasis_kebili"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Dattes Deglet Nour Branchées de Douz",
                "Régimes entiers de Deglet Nour dorées sélectionnés dans la région de Douz (Kébili). Texture fondante et conservation naturelle optimale.",
                CategorieProduit.DATTES,
                new BigDecimal("21.00"),
                "coffret 2kg",
                40,
                "Kébili",
                "Coopérative Oasis El Jemna",
                "+216 75 490 120",
                "/images/deglet-nour.png",
                StatutProduit.PUBLIE,
                "oasis_kebili"
        ));

        // --- Producteur : palmeraie_tozeur (Tozeur) ---
        creerAvecId(new ProduitLocal(
                null,
                "Dattes Allig & Sirop de Dattes (Rob)",
                "Assortiment de dattes Allig de l'oasis de Tozeur accompagné d'un flacon de sirop de dattes artisanal cuit lentement au feu doux.",
                CategorieProduit.DATTES,
                new BigDecimal("22.00"),
                "lot",
                30,
                "Tozeur",
                "Palmeraie Dar El Jérid",
                "+216 76 452 780",
                "/images/rob-dattes-tozeur.png",
                StatutProduit.PUBLIE,
                "palmeraie_tozeur"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Pâte de Dattes Traditionnelle de Nefta",
                "Préparation onctueuse 100 % fruits de la corbeille de Nefta (Tozeur) sans sucre raffiné ajouté. Lot saisonnier momentanément épuisé.",
                CategorieProduit.DATTES,
                new BigDecimal("15.50"),
                "pot 400g",
                0,
                "Tozeur",
                "Palmeraie Dar El Jérid",
                "+216 76 452 780",
                "/images/rob-dattes-tozeur.png",
                StatutProduit.INDISPONIBLE,
                "palmeraie_tozeur"
        ));

        // --- Producteur : artisan_tataouine (Tataouine) ---
        creerAvecId(new ProduitLocal(
                null,
                "Margoum Tissé Main de Tataouine",
                "Tapis berbère authentique tissé sur métier traditionnel en laine pure teinte aux pigments naturels. Motifs géométriques du Sud tunisien.",
                CategorieProduit.ARTISANAT,
                new BigDecimal("290.00"),
                "pièce",
                6,
                "Tataouine",
                "Atelier Ksar Ouled Soltane",
                "+216 75 861 904",
                "/images/margoum-tataouine.png",
                StatutProduit.PUBLIE,
                "artisan_tataouine"
        ));

        // --- Producteur : poterie_djerba (Médenine) ---
        creerAvecId(new ProduitLocal(
                null,
                "Poterie Traditionnelle de Guellala",
                "Amphore et plats en terre cuite façonnés au tour par les maîtres potiers de Guellala (Médenine) et cuits au four traditionnel.",
                CategorieProduit.ARTISANAT,
                new BigDecimal("65.00"),
                "pièce",
                14,
                "Médenine",
                "Atelier Guellala Djerba",
                "+216 75 654 218",
                "/images/poterie-guellala.png",
                StatutProduit.PUBLIE,
                "poterie_djerba"
        ));

        // --- Producteur : moulin_gafsa (Gafsa) ---
        creerAvecId(new ProduitLocal(
                null,
                "Bsissa Artisanale aux Céréales & Fenouil",
                "Mélange torréfié sur pierre d'orge, pois chiches, lentilles et épices préparé à Gafsa. Idéale pour un petit-déjeuner énergétique.",
                CategorieProduit.AUTRE,
                new BigDecimal("16.50"),
                "kg",
                38,
                "Gafsa",
                "Moulin El Oued Gafsa",
                "+216 76 218 530",
                "/images/bsissa-sud.png",
                StatutProduit.PUBLIE,
                "moulin_gafsa"
        ));

        // --- Producteur : terroir_nabeul (Nabeul) ---
        creerAvecId(new ProduitLocal(
                null,
                "Harissa Traditionnelle du Cap Bon",
                "Piments rouges séchés au soleil de Nabeul, pilés avec de l'ail frais, du carvi et de la coriandre puis nappés d'huile d'olive vierge.",
                CategorieProduit.AUTRE,
                new BigDecimal("12.00"),
                "pot 350g",
                52,
                "Nabeul",
                "Domaine Cap Bon Nabeul",
                "+216 72 285 410",
                "/images/harissa-nabeul.png",
                StatutProduit.PUBLIE,
                "terroir_nabeul"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Eau de Fleur d'Oranger de Nabeul (Zhar)",
                "Distillation artisanale à l'alambic en cuivre de fleurs de bigaradier cueillies à l'aube dans les vergers de Nabeul.",
                CategorieProduit.AUTRE,
                new BigDecimal("19.50"),
                "flacon 500ml",
                34,
                "Nabeul",
                "Domaine Cap Bon Nabeul",
                "+216 72 285 410",
                "/images/eau-fleur-oranger.png",
                StatutProduit.PUBLIE,
                "terroir_nabeul"
        ));

        // --- Producteur : rucher_zaghouan (Zaghouan) ---
        creerAvecId(new ProduitLocal(
                null,
                "Miel de Romarin Sauvage de Zaghouan",
                "Miel monofloral récolté au pied du Djebel Zaghouan. Extraction à froid non chauffée pour préserver ses arômes boisés.",
                CategorieProduit.AUTRE,
                new BigDecimal("48.00"),
                "pot 500g",
                18,
                "Zaghouan",
                "Rucher Djebel Zaghouan",
                "+216 72 675 309",
                "/images/miel-romarin.png",
                StatutProduit.PUBLIE,
                "rucher_zaghouan"
        ));

        // --- Producteur : huilerie_sfax (Sfax) ---
        creerAvecId(new ProduitLocal(
                null,
                "Huile d'Olive Chemlali de Sfax",
                "Huile d'olive douce et équilibrée issue des oliveraies historiques de Sfax. Idéale pour la cuisine méditerranéenne quotidienne.",
                CategorieProduit.HUILE_OLIVE,
                new BigDecimal("28.50"),
                "litre",
                65,
                "Sfax",
                "Huilerie Domaine El Hencha",
                "+216 74 830 220",
                "/images/huile-sfax.png",
                StatutProduit.PUBLIE,
                "huilerie_sfax"
        ));

        // --- Producteur : tissage_kairouan (Kairouan) ---
        creerAvecId(new ProduitLocal(
                null,
                "Tapis Traditionnel Noué Main de Kairouan",
                "Pièce artisanale nouée main à Kairouan en pure laine peignée selon le motif ancestral Alloucha aux tons naturels crème, sable et terracotta.",
                CategorieProduit.ARTISANAT,
                new BigDecimal("420.00"),
                "pièce",
                4,
                "Kairouan",
                "Coopérative Tisseuses de Kairouan",
                "+216 77 231 540",
                "/images/tapis-kairouan.png",
                StatutProduit.PUBLIE,
                "tissage_kairouan"
        ));
    }

    private ProduitLocal creerAvecId(ProduitLocal produit) {
        long id = sequence.incrementAndGet();
        produit.setId(id);
        stockage.put(id, copie(produit));
        return copie(produit);
    }

    public List<ProduitLocal> findAll() {
        return stockage.values().stream()
                .sorted(Comparator.comparing(ProduitLocal::getId))
                .map(this::copie)
                .collect(Collectors.toList());
    }

    public Optional<ProduitLocal> findById(Long id) {
        ProduitLocal produit = stockage.get(id);
        return Optional.ofNullable(produit).map(this::copie);
    }

    public ProduitLocal save(ProduitLocal produit) {
        if (produit.getId() == null) {
            return creerAvecId(produit);
        }
        stockage.put(produit.getId(), copie(produit));
        return copie(produit);
    }

    public boolean existsById(Long id) {
        return stockage.containsKey(id);
    }

    public void deleteById(Long id) {
        stockage.remove(id);
    }

    public List<ProduitLocal> findByNomContainingIgnoreCase(String nom) {
        String cible = normaliser(nom);
        return stockage.values().stream()
                .filter(p -> p.getNom() != null && normaliser(p.getNom()).contains(cible))
                .sorted(Comparator.comparing(ProduitLocal::getId))
                .map(this::copie)
                .collect(Collectors.toList());
    }

    public List<ProduitLocal> findByRegionIgnoreCase(String region) {
        String cible = normaliser(region);
        return stockage.values().stream()
                .filter(p -> p.getRegion() != null && normaliser(p.getRegion()).equals(cible))
                .sorted(Comparator.comparing(ProduitLocal::getId))
                .map(this::copie)
                .collect(Collectors.toList());
    }

    public List<ProduitLocal> findByCategorie(CategorieProduit categorie) {
        return stockage.values().stream()
                .filter(p -> p.getCategorie() == categorie)
                .sorted(Comparator.comparing(ProduitLocal::getId))
                .map(this::copie)
                .collect(Collectors.toList());
    }

    private String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sansAccents.trim().toLowerCase();
    }

    private ProduitLocal copie(ProduitLocal source) {
        return new ProduitLocal(
                source.getId(),
                source.getNom(),
                source.getDescription(),
                source.getCategorie(),
                source.getPrix(),
                source.getUnite(),
                source.getQuantiteDisponible(),
                source.getRegion(),
                source.getNomProducteur(),
                source.getContactProducteur(),
                source.getImageUrl(),
                source.getStatut(),
                source.getProprietaire()
        );
    }
}
