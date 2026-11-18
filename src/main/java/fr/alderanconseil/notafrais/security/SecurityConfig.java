package fr.alderanconseil.notafrais.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.csrf.CsrfFilter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * Sécurité de l'application : authentification sans session par jeton JWT (cookie HttpOnly
 * pour les pages via {@link JwtCookieAuthenticationFilter}, en-tête Bearer pour l'API via le
 * serveur de ressources OAuth2), rôles hiérarchiques et protection CSRF des formulaires.
 *
 * <p>Les règles fines (qui voit ou valide quelle note) sont dans
 * {@code ExpenseAuthorizationService} ; ici, seulement le rôle minimal de chaque route.
 */
@Configuration
public class SecurityConfig {

    private static final Logger LOG = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    SecurityFilterChain filtresDeSecurite(HttpSecurity http, JwtDecoder decodeur,
                                          CurrentUserAuthenticationConverter convertisseur,
                                          SecurityErrorHandlers erreurs) throws Exception {
        http
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(cache -> cache.disable())
                .logout(deconnexion -> deconnexion.disable())
                .csrf(csrf -> csrf
                        .csrfTokenRepository(new CookieCsrfTokenRepository())
                        // L'API authentifiée par en-tête n'est pas exposée au CSRF (pas de cookie envoyé d'office).
                        .ignoringRequestMatchers(requete -> requete.getHeader(HttpHeaders.AUTHORIZATION) != null)
                        .ignoringRequestMatchers("/api/auth/token"))
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class)
                // Pages : jeton du cookie, soumis au CSRF (voir JwtCookieAuthenticationFilter).
                .addFilterAfter(new JwtCookieAuthenticationFilter(decodeur, convertisseur, erreurs),
                        BearerTokenAuthenticationFilter.class)
                .authorizeHttpRequests(regles -> regles
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                        .requestMatchers("/connexion", "/api/auth/token", "/acces-refuse",
                                "/css/**", "/fonts/**", "/error").permitAll()
                        .requestMatchers("/compte-en-attente", "/deconnexion", "/mon-compte").authenticated()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/rapports/**", "/export/**").hasRole("RH")
                        .anyRequest().hasRole("EMPLOYEE"))
                // API : jeton de l'en-tête Authorization: Bearer uniquement.
                .oauth2ResourceServer(serveur -> serveur
                        .jwt(jwt -> jwt.decoder(decodeur).jwtAuthenticationConverter(convertisseur))
                        .authenticationEntryPoint(erreurs)
                        .accessDeniedHandler(erreurs))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(erreurs)
                        .accessDeniedHandler(erreurs));
        return http.build();
    }

    /**
     * Hiérarchie des rôles : chaque rôle inclut les permissions des rôles inférieurs.
     */
    @Bean
    static RoleHierarchy hierarchieDesRoles() {
        return RoleHierarchyImpl.fromHierarchy("""
                ROLE_ADMIN > ROLE_RH
                ROLE_RH > ROLE_EMPLOYEE
                ROLE_EMPLOYEE > ROLE_USER
                """);
    }

    @Bean
    PasswordEncoder encodeurDeMotsDePasse() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /**
     * Clé HMAC de signature des jetons : {@code NOTAFRAIS_JWT_SECRET} (au moins 32 octets),
     * sinon une clé aléatoire, qui invalide les jetons à chaque redémarrage.
     */
    @Bean
    SecretKey cleDeSignatureJwt(@Value("${notafrais.securite.jwt.secret:}") String secret) {
        byte[] octets;
        if (secret == null || secret.isBlank()) {
            octets = new byte[32];
            new SecureRandom().nextBytes(octets);
            LOG.warn("NOTAFRAIS_JWT_SECRET absent : clé de signature aléatoire, les connexions seront perdues "
                    + "au redémarrage. Définir NOTAFRAIS_JWT_SECRET en production.");
        } else {
            octets = secret.getBytes(StandardCharsets.UTF_8);
            if (octets.length < 32) {
                throw new IllegalStateException("NOTAFRAIS_JWT_SECRET doit faire au moins 32 octets (HS256).");
            }
        }
        return new SecretKeySpec(octets, "HmacSHA256");
    }

    @Bean
    JwtEncoder encodeurJwt(SecretKey cle) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(cle));
    }

    @Bean
    JwtDecoder decodeurJwt(SecretKey cle) {
        NimbusJwtDecoder decodeur = NimbusJwtDecoder.withSecretKey(cle).macAlgorithm(MacAlgorithm.HS256).build();
        decodeur.setJwtValidator(JwtValidators.createDefaultWithIssuer(JwtService.EMETTEUR));
        return decodeur;
    }
}
