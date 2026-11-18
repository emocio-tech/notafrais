package fr.alderanconseil.notafrais.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * Cookie qui transporte le jeton JWT des pages HTML : HttpOnly (inaccessible au JavaScript),
 * SameSite=Lax, Secure sauf si {@code notafrais.securite.cookie-secure=false} (HTTP local).
 */
@Component
public class JwtCookieFactory {

    /** Nom du cookie portant le jeton. */
    public static final String NOM = "NOTAFRAIS_JWT";

    private final JwtService jwtService;
    private final boolean securise;

    public JwtCookieFactory(JwtService jwtService,
                            @Value("${notafrais.securite.cookie-secure:true}") boolean securise) {
        this.jwtService = jwtService;
        this.securise = securise;
    }

    /**
     * Cookie portant le jeton, valable aussi longtemps que lui.
     */
    public ResponseCookie creer(String jeton) {
        return base(jeton).maxAge(jwtService.getDuree()).build();
    }

    /**
     * Cookie vide expiré, qui efface le jeton du navigateur.
     */
    public ResponseCookie supprimer() {
        return base("").maxAge(0).build();
    }

    private ResponseCookie.ResponseCookieBuilder base(String valeur) {
        return ResponseCookie.from(NOM, valeur)
                .httpOnly(true)
                .secure(securise)
                .sameSite("Lax")
                .path("/");
    }
}
