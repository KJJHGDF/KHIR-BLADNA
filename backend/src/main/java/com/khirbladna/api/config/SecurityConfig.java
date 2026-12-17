package com.khirbladna.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.khirbladna.api.exception.ErrorResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final ObjectMapper objectMapper;

    public SecurityConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/", "/index.html").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/images/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/comptes").hasRole("ADMIN")
                        .requestMatchers("/api/auth/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/produits/mes-produits").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/produits", "/api/produits/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/produits", "/api/produits/**").hasRole("PRODUCTEUR")
                        .requestMatchers(HttpMethod.PUT, "/api/produits/**").hasAnyRole("PRODUCTEUR", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/produits/**").hasAnyRole("PRODUCTEUR", "ADMIN")
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> basic.authenticationEntryPoint(jsonAuthenticationEntryPoint()))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jsonAuthenticationEntryPoint())
                        .accessDeniedHandler(jsonAccessDeniedHandler())
                );

        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint jsonAuthenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setHeader("WWW-Authenticate", "Basic realm=\"KhirBladna\"");

            ErrorResponse error = new ErrorResponse(
                    HttpStatus.UNAUTHORIZED.value(),
                    "NON_AUTORISE",
                    "Authentification HTTP Basic requise ou identifiants invalides.",
                    null
            );
            response.getWriter().write(objectMapper.writeValueAsString(error));
        };
    }

    @Bean
    public AccessDeniedHandler jsonAccessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

            ErrorResponse error = new ErrorResponse(
                    HttpStatus.FORBIDDEN.value(),
                    "ACCES_REFUSE",
                    "Droits insuffisants pour effectuer cette opération.",
                    null
            );
            response.getWriter().write(objectMapper.writeValueAsString(error));
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public InMemoryUserDetailsManager userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails producteur = User.builder()
                .username("producteur")
                .password(passwordEncoder.encode("khirbladna2026"))
                .roles("PRODUCTEUR")
                .build();

        UserDetails oasisKebili = User.builder()
                .username("oasis_kebili")
                .password(passwordEncoder.encode("kebili2026"))
                .roles("PRODUCTEUR")
                .build();

        UserDetails palmeraieTozeur = User.builder()
                .username("palmeraie_tozeur")
                .password(passwordEncoder.encode("tozeur2026"))
                .roles("PRODUCTEUR")
                .build();

        UserDetails artisanTataouine = User.builder()
                .username("artisan_tataouine")
                .password(passwordEncoder.encode("tataouine2026"))
                .roles("PRODUCTEUR")
                .build();

        UserDetails poterieDjerba = User.builder()
                .username("poterie_djerba")
                .password(passwordEncoder.encode("djerba2026"))
                .roles("PRODUCTEUR")
                .build();

        UserDetails moulinGafsa = User.builder()
                .username("moulin_gafsa")
                .password(passwordEncoder.encode("gafsa2026"))
                .roles("PRODUCTEUR")
                .build();

        UserDetails terroirNabeul = User.builder()
                .username("terroir_nabeul")
                .password(passwordEncoder.encode("nabeul2026"))
                .roles("PRODUCTEUR")
                .build();

        UserDetails rucherZaghouan = User.builder()
                .username("rucher_zaghouan")
                .password(passwordEncoder.encode("zaghouan2026"))
                .roles("PRODUCTEUR")
                .build();

        UserDetails huilerieSfax = User.builder()
                .username("huilerie_sfax")
                .password(passwordEncoder.encode("sfax2026"))
                .roles("PRODUCTEUR")
                .build();

        UserDetails tissageKairouan = User.builder()
                .username("tissage_kairouan")
                .password(passwordEncoder.encode("kairouan2026"))
                .roles("PRODUCTEUR")
                .build();

        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin2026"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(
                producteur, oasisKebili, palmeraieTozeur, artisanTataouine,
                poterieDjerba, moulinGafsa, terroirNabeul, rucherZaghouan,
                huilerieSfax, tissageKairouan, admin
        );
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://127.0.0.1:5173",
                "http://localhost:4173",
                "http://localhost:3000"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setExposedHeaders(List.of("Location"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
