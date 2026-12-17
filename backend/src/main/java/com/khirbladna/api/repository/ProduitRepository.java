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
        creerAvecId(new ProduitLocal(
                null,
                "Dattes Deglet Nour de Kébili",
                "Dattes Deglet Nour dorées et translucides récoltées à la main dans l'oasis de Jemna. Réputées pour leur goût de miel subtil et leur fraîcheur naturelle sans ajout.",
                CategorieProduit.DATTES,
                new BigDecimal("18.50"),
                "kg",
                45,
                "Kébili",
                "Coopérative Oasis El Jemna",
                "+216 75 490 120",
                "/images/deglet-nour.png",
                StatutProduit.PUBLIE
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Huile d'Olive Vierge Extra de Matmata",
                "Huile d'olive première pression à froid issue des oliveraies en terrasses de Matmata (variété Chemlali et Zalmati). Arôme fruité intense et faible acidité.",
                CategorieProduit.HUILE_OLIVE,
                new BigDecimal("32.00"),
                "litre",
                28,
                "Gabès",
                "Domaine Jbel Matmata",
                "+216 75 240 315",
                "/images/huile-olive-matmata.png",
                StatutProduit.PUBLIE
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
                "Association Femmes de Chenini",
                "+216 75 278 440",
                "/images/henne-gabes.png",
                StatutProduit.PUBLIE,
                "oasis_gabes"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Margoum Tissé Main de Tataouine",
                "Tapis berbère authentique tissé sur métier traditionnel en laine pure teinte aux pigments naturels. Motifs géométriques ancestraux du Sud tunisien.",
                CategorieProduit.ARTISANAT,
                new BigDecimal("290.00"),
                "pièce",
                6,
                "Tataouine",
                "Atelier Ksar Ouled Soltane",
                "+216 75 861 904",
                "/images/margoum-tataouine.png",
                StatutProduit.PUBLIE,
                "artisan_sud"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Poterie Traditionnelle de Guellala",
                "Amphore et plats en terre cuite façonnés au tour par les maîtres potiers de Guellala et cuits au four traditionnel. Pièce décorative et culinaire.",
                CategorieProduit.ARTISANAT,
                new BigDecimal("65.00"),
                "pièce",
                14,
                "Médenine",
                "Maître Potier Ali Ben Salem",
                "+216 75 654 218",
                "/images/poterie-guellala.png",
                StatutProduit.PUBLIE,
                "artisan_sud"
        ));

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
                "producteur"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Bsissa Artisanale aux Céréales & Fenouil",
                "Mélange torréfié sur pierre d'orge, pois chiches, lentilles et épices du Sud (coriandre, fenouil, anis). Idéale pour un petit-déjeuner énergétique avec de l'huile d'olive.",
                CategorieProduit.AUTRE,
                new BigDecimal("16.50"),
                "kg",
                38,
                "Gafsa",
                "Moulin El Oued",
                "+216 76 218 530",
                "/images/bsissa-sud.png",
                StatutProduit.PUBLIE,
                "producteur"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Huile d'Olive Bio Récolte Précoce de Zarat",
                "Cuvée limitée pressée en début de saison à Zarat (gouvernorat de Gabès). Notes herbacées d'amande verte. Stock épuisé jusqu'à la prochaine récolte.",
                CategorieProduit.HUILE_OLIVE,
                new BigDecimal("36.00"),
                "bouteille 750ml",
                0,
                "Gabès",
                "Huilerie El Oasis Zarat",
                "+216 75 291 008",
                "/images/huile-zarat.png",
                StatutProduit.INDISPONIBLE,
                "oasis_gabes"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Grenades Rouges de l'Oasis de Gabès",
                "Grenades juteuses et sucrées cultivées sous les palmiers de Chenini et Kettana. Récolte fraîche triée à la main, riches en antioxydants.",
                CategorieProduit.AUTRE,
                new BigDecimal("7.50"),
                "kg",
                75,
                "Gabès",
                "Verger El Chatt Oasis",
                "+216 75 234 890",
                "/images/grenades-gabes.png",
                StatutProduit.PUBLIE,
                "oasis_gabes"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Dattes Deglet Nour Branchées de Douz",
                "Régimes entiers de Deglet Nour dorées sélectionnés aux portes du désert à Douz. Texture fondante et conservation naturelle optimale.",
                CategorieProduit.DATTES,
                new BigDecimal("21.00"),
                "coffret 2kg",
                40,
                "Kébili",
                "Domaine Sabria Palmiers",
                "+216 75 470 612",
                "/images/deglet-nour.png",
                StatutProduit.PUBLIE,
                "producteur"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Miel de Romarin Sauvage de Zaghouan",
                "Miel monofloral récolté au pied du Djebel Zaghouan. Extraction à froid non chauffée pour préserver ses arômes boisés et ses bienfaits.",
                CategorieProduit.AUTRE,
                new BigDecimal("48.00"),
                "pot 500g",
                18,
                "Zaghouan",
                "Rucher Djebel El Ain",
                "+216 72 675 309",
                "/images/miel-romarin.png",
                StatutProduit.PUBLIE,
                "terroir_nord"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Harissa Traditionnelle du Cap Bon",
                "Piments rouges séchés au soleil de Nabeul, pilés avec de l'ail frais, du carvi et de la coriandre puis nappés d'huile d'olive vierge.",
                CategorieProduit.AUTRE,
                new BigDecimal("12.00"),
                "pot 350g",
                52,
                "Nabeul",
                "Atelier Dar El Felfel",
                "+216 72 285 410",
                "/images/harissa-nabeul.png",
                StatutProduit.PUBLIE,
                "terroir_nord"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Eau de Fleur d'Oranger de Nabeul (Zhar)",
                "Distillation artisanale à l'alambic en cuivre de fleurs de bigaradier cueillies à l'aube dans les vergers de Nabeul. Arôme pur et délicat.",
                CategorieProduit.AUTRE,
                new BigDecimal("19.50"),
                "flacon 500ml",
                34,
                "Nabeul",
                "Distillerie El Mansoura",
                "+216 72 224 198",
                "/images/eau-fleur-oranger.png",
                StatutProduit.PUBLIE,
                "terroir_nord"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Huile d'Olive Chemlali de Sfax",
                "Huile d'olive douce et équilibrée issue des oliveraies historiques de Sfax. Idéale pour la cuisine méditerranéenne quotidienne et les assaisonnements.",
                CategorieProduit.HUILE_OLIVE,
                new BigDecimal("28.50"),
                "litre",
                65,
                "Sfax",
                "Huilerie Domaine El Hencha",
                "+216 74 830 220",
                "/images/huile-sfax.png",
                StatutProduit.PUBLIE,
                "producteur"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Tapis Traditionnel Noué Main de Kairouan",
                "Pièce artisanale nouée main en pure laine peignée selon le motif ancestral Alloucha aux tons naturels crème, sable et terracotta.",
                CategorieProduit.ARTISANAT,
                new BigDecimal("420.00"),
                "pièce",
                4,
                "Kairouan",
                "Coopérative Tisseuses de Kairouan",
                "+216 77 231 540",
                "/images/tapis-kairouan.png",
                StatutProduit.PUBLIE,
                "artisan_sud"
        ));

        creerAvecId(new ProduitLocal(
                null,
                "Confiture & Pâte de Dattes de Nefta",
                "Préparation onctueuse 100 % fruits de la corbeille de Nefta sans sucre raffiné ajouté. Lot saisonnier momentanément épuisé.",
                CategorieProduit.DATTES,
                new BigDecimal("15.50"),
                "pot 400g",
                0,
                "Tozeur",
                "Atelier Femmes de Nefta",
                "+216 76 430 118",
                "/images/rob-dattes-tozeur.png",
                StatutProduit.INDISPONIBLE,
                "producteur"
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
