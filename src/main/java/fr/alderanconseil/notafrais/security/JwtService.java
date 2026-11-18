package fr.alderanconseil.notafrais.security;

import fr.alderanconseil.notafrais.model.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * Émission des jetons JWT (HS256) : l'email du compte en {@code sub}, son rôle à titre
 * indicatif, et une expiration ({@code notafrais.securite.jwt.duree}, 8 h par défaut).
 */
@Service
public class JwtService {

    static final String EMETTEUR = "notafrais";

    private final JwtEncoder encodeur;
    private final Duration duree;

    public JwtService(JwtEncoder encodeur, @Value("${notafrais.securite.jwt.duree:8h}") Duration duree) {
        this.encodeur = encodeur;
        this.duree = duree;
    }

    /**
     * Émet un jeton pour le compte donné, valable {@link #getDuree()}.
     */
    public String emettre(String email, Role role) {
        return emettre(email, role, duree);
    }

    /**
     * Émet un jeton pour le compte donné, avec une durée de validité choisie
     * (négative pour un jeton déjà expiré, utile aux tests).
     */
    public String emettre(String email, Role role, Duration validite) {
        Instant maintenant = Instant.now();
        JwtClaimsSet revendications = JwtClaimsSet.builder()
                .issuer(EMETTEUR)
                .issuedAt(validite.isNegative() ? maintenant.plus(validite).minusSeconds(60) : maintenant)
                .expiresAt(maintenant.plus(validite))
                .subject(email)
                .claim("role", role.name())
                .build();
        JwsHeader entete = JwsHeader.with(MacAlgorithm.HS256).build();
        return encodeur.encode(JwtEncoderParameters.from(entete, revendications)).getTokenValue();
    }

    /**
     * Durée de validité d'un jeton.
     */
    public Duration getDuree() {
        return duree;
    }
}
