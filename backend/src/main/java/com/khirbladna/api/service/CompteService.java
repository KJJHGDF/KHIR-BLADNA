package com.khirbladna.api.service;

import com.khirbladna.api.model.CompteProducteur;
import com.khirbladna.api.model.InscriptionRequest;
import jakarta.annotation.PostConstruct;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class CompteService {

    private final InMemoryUserDetailsManager userDetailsManager;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, CompteProducteur> profils = new ConcurrentHashMap<>();

    public CompteService(InMemoryUserDetailsManager userDetailsManager, PasswordEncoder passwordEncoder) {
        this.userDetailsManager = userDetailsManager;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void initialiserProfils() {
        profils.put("producteur", new CompteProducteur(
                "producteur", "Coopérative Oasis de Gabès", "Gabès", "+216 75 240 315", List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("oasis_kebili", new CompteProducteur(
                "oasis_kebili", "Coopérative Oasis El Jemna", "Kébili", "+216 75 490 120", List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("palmeraie_tozeur", new CompteProducteur(
                "palmeraie_tozeur", "Palmeraie Dar El Jérid", "Tozeur", "+216 76 452 780", List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("artisan_tataouine", new CompteProducteur(
                "artisan_tataouine", "Atelier Ksar Ouled Soltane", "Tataouine", "+216 75 861 904", List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("poterie_djerba", new CompteProducteur(
                "poterie_djerba", "Atelier Guellala Djerba", "Médenine", "+216 75 654 218", List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("moulin_gafsa", new CompteProducteur(
                "moulin_gafsa", "Moulin El Oued Gafsa", "Gafsa", "+216 76 218 530", List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("terroir_nabeul", new CompteProducteur(
                "terroir_nabeul", "Domaine Cap Bon Nabeul", "Nabeul", "+216 72 285 410", List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("rucher_zaghouan", new CompteProducteur(
                "rucher_zaghouan", "Rucher Djebel Zaghouan", "Zaghouan", "+216 72 675 309", List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("huilerie_sfax", new CompteProducteur(
                "huilerie_sfax", "Huilerie Domaine El Hencha", "Sfax", "+216 74 830 220", List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("tissage_kairouan", new CompteProducteur(
                "tissage_kairouan", "Coopérative Tisseuses de Kairouan", "Kairouan", "+216 77 231 540", List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("admin", new CompteProducteur(
                "admin", "Administration Plateforme", "Tunisie", "contact@khirbladna.tn", List.of("ROLE_ADMIN")
        ));
    }

    public CompteProducteur inscrireProducteur(InscriptionRequest req) {
        String username = req.getUsername().trim().toLowerCase();
        if (userDetailsManager.userExists(username)) {
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà utilisé : " + username);
        }

        UserDetails nouveau = User.builder()
                .username(username)
                .password(passwordEncoder.encode(req.getPassword()))
                .roles("PRODUCTEUR")
                .build();
        userDetailsManager.createUser(nouveau);

        CompteProducteur profil = new CompteProducteur(
                username,
                req.getNomProducteur().trim(),
                req.getRegion().trim(),
                req.getContactProducteur().trim(),
                List.of("ROLE_PRODUCTEUR")
        );
        profils.put(username, profil);
        return profil;
    }

    public CompteProducteur consulterProfil(String username, List<String> roles) {
        CompteProducteur existant = profils.get(username);
        if (existant != null) {
            return existant;
        }
        return new CompteProducteur(username, username, "Tunisie", "", roles);
    }

    public CompteProducteur trouverProfilParUsername(String username) {
        return profils.get(username);
    }

    public List<CompteProducteur> listerTousLesComptes() {
        return profils.values().stream()
                .sorted(Comparator.comparing(CompteProducteur::getUsername))
                .collect(Collectors.toList());
    }

    public List<String> extraireRoles(UserDetails details) {
        return details.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }
}
