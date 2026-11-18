package fr.alderanconseil.notafrais.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Charge le jeton CSRF avant l'écriture de la réponse : le cookie {@code XSRF-TOKEN} est ainsi
 * posé avant que Thymeleaf ne commence à envoyer la page (sinon il arriverait trop tard).
 */
public class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain chaine)
            throws ServletException, IOException {
        CsrfToken jeton = (CsrfToken) requete.getAttribute(CsrfToken.class.getName());
        if (jeton != null) {
            jeton.getToken();
        }
        chaine.doFilter(requete, reponse);
    }
}
