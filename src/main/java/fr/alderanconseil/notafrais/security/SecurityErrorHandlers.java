package fr.alderanconseil.notafrais.security;

import fr.alderanconseil.notafrais.model.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Réponses de sécurité, en page HTML pour un navigateur ou en JSON {@code {"erreur": "..."}}
 * pour l'API :
 * <ul>
 *     <li>non authentifié (ou jeton expiré) : redirection vers {@code /connexion}, ou 401 ;</li>
 *     <li>compte {@code ROLE_USER} : redirection vers {@code /compte-en-attente} ;</li>
 *     <li>accès refusé ou formulaire sans jeton CSRF : page d'erreur 403, ou 403.</li>
 * </ul>
 */
@Component
public class SecurityErrorHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

    /** Attribut de requête portant le message de la page d'accès refusé. */
    public static final String ATTRIBUT_MESSAGE = "notafrais.messageAccesRefuse";

    private final JwtCookieFactory cookies;

    public SecurityErrorHandlers(JwtCookieFactory cookies) {
        this.cookies = cookies;
    }

    @Override
    public void commence(HttpServletRequest requete, HttpServletResponse reponse, AuthenticationException erreur)
            throws IOException {
        boolean jetonInvalide = JwtCookieAuthenticationFilter.lireJeton(requete) != null;
        if (attendHtml(requete)) {
            if (jetonInvalide) {
                // Jeton expiré ou falsifié : on l'efface pour ne pas boucler sur la connexion.
                reponse.addHeader(HttpHeaders.SET_COOKIE, cookies.supprimer().toString());
            }
            reponse.sendRedirect(jetonInvalide ? "/connexion?expiree" : "/connexion");
            return;
        }
        repondreEnJson(reponse, HttpServletResponse.SC_UNAUTHORIZED,
                "Authentification requise : connectez-vous ou fournissez un jeton valide.");
    }

    @Override
    public void handle(HttpServletRequest requete, HttpServletResponse reponse, AccessDeniedException erreur)
            throws IOException, ServletException {
        String message = erreur instanceof CsrfException
                ? "Le formulaire a expiré ou n'est pas valide : rechargez la page puis recommencez."
                : "Votre rôle ne vous permet pas d'accéder à cette page.";
        if (!attendHtml(requete)) {
            repondreEnJson(reponse, HttpServletResponse.SC_FORBIDDEN, erreur instanceof CsrfException
                    ? "Jeton CSRF manquant ou invalide." : "Accès refusé : votre rôle ne permet pas cette action.");
            return;
        }
        if (!(erreur instanceof CsrfException) && estCompteSansAcces()) {
            reponse.sendRedirect("/compte-en-attente");
            return;
        }
        requete.setAttribute(ATTRIBUT_MESSAGE, message);
        reponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
        requete.getRequestDispatcher("/acces-refuse").forward(requete, reponse);
    }

    private static boolean estCompteSansAcces() {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        return authentification != null && authentification.getPrincipal() instanceof CurrentUser utilisateur
                && utilisateur.role() == Role.ROLE_USER;
    }

    private static boolean attendHtml(HttpServletRequest requete) {
        String accept = requete.getHeader(HttpHeaders.ACCEPT);
        return accept != null && accept.contains(MediaType.TEXT_HTML_VALUE);
    }

    private static void repondreEnJson(HttpServletResponse reponse, int statut, String message) throws IOException {
        reponse.setStatus(statut);
        reponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        reponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
        reponse.getWriter().write("{\"erreur\":\"" + message.replace("\"", "\\\"") + "\"}");
    }
}
