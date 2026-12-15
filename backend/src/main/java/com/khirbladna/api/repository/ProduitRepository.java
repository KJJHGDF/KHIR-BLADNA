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
                StatutProduit.PUBLIE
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
                StatutProduit.PUBLIE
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
                StatutProduit.PUBLIE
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
                StatutProduit.PUBLIE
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
                StatutProduit.PUBLIE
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
                StatutProduit.INDISPONIBLE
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
