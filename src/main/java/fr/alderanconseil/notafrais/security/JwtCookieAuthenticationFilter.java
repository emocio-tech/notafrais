package fr.alderanconseil.notafrais.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;

/**
 * Authentifie les pages HTML par le jeton JWT du cookie {@link JwtCookieFactory#NOM}.
 *
 * <p>Ce filtre est volontairement distinct du serveur de ressources OAuth2, qui ne lit que
 * l'en-tête {@code Authorization: Bearer} : ce dernier exempte de CSRF toute requête porteuse
 * d'un jeton, ce qui est juste pour un en-tête (jamais envoyé d'office par le navigateur) mais
 * pas pour un cookie. Les requêtes authentifiées par cookie restent donc soumises au CSRF.
 *
 * <p>Un jeton invalide ou expiré déclenche le point d'entrée d'authentification, qui efface le
 * cookie et renvoie vers la connexion.
 */
public class JwtCookieAuthenticationFilter extends OncePerRequestFilter {

    private final JwtDecoder decodeur;
    private final CurrentUserAuthenticationConverter convertisseur;
    private final AuthenticationEntryPoint pointDEntree;

    public JwtCookieAuthenticationFilter(JwtDecoder decodeur, CurrentUserAuthenticationConverter convertisseur,
                                         AuthenticationEntryPoint pointDEntree) {
        this.decodeur = decodeur;
        this.convertisseur = convertisseur;
        this.pointDEntree = pointDEntree;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain chaine)
            throws ServletException, IOException {
        String jeton = lireJeton(requete);
        boolean dejaAuthentifie = SecurityContextHolder.getContext().getAuthentication() != null;
        if (jeton == null || dejaAuthentifie) {
            chaine.doFilter(requete, reponse);
            return;
        }
        try {
            AbstractAuthenticationToken authentification = convertisseur.convert(decodeur.decode(jeton));
            SecurityContext contexte = SecurityContextHolder.createEmptyContext();
            contexte.setAuthentication(authentification);
            SecurityContextHolder.setContext(contexte);
        } catch (JwtException | AuthenticationException invalide) {
            SecurityContextHolder.clearContext();
            pointDEntree.commence(requete, reponse,
                    new InvalidBearerTokenException("Jeton invalide ou expiré.", invalide));
            return;
        }
        chaine.doFilter(requete, reponse);
    }

    /**
     * Jeton porté par le cookie, ou {@code null} s'il est absent ou vide.
     */
    static String lireJeton(HttpServletRequest requete) {
        Cookie[] cookies = requete.getCookies();
        if (cookies == null) {
            return null;
        }
        return Arrays.stream(cookies)
                .filter(cookie -> JwtCookieFactory.NOM.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(valeur -> valeur != null && !valeur.isBlank())
                .findFirst()
                .orElse(null);
    }
}
