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
                "producteur",
                "Coopérative Oasis El Jemna",
                "Kébili",
                "+216 75 490 120",
                List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("oasis_gabes", new CompteProducteur(
                "oasis_gabes",
                "Association Femmes de Chenini",
                "Gabès",
                "+216 75 278 440",
                List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("artisan_sud", new CompteProducteur(
                "artisan_sud",
                "Atelier Ksar Ouled Soltane",
                "Tataouine",
                "+216 75 861 904",
                List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("terroir_nord", new CompteProducteur(
                "terroir_nord",
                "Domaine Cap Bon & Montagne",
                "Nabeul",
                "+216 72 285 410",
                List.of("ROLE_PRODUCTEUR")
        ));
        profils.put("admin", new CompteProducteur(
                "admin",
                "Administration Plateforme",
                "Tunisie",
                "contact@khirbladna.tn",
                List.of("ROLE_ADMIN")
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
