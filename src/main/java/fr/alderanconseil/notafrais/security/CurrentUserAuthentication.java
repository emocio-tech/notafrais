package fr.alderanconseil.notafrais.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

/**
 * Authentification issue d'un jeton JWT valide : le principal est le {@link CurrentUser}.
 */
public class CurrentUserAuthentication extends AbstractAuthenticationToken {

    private final CurrentUser utilisateur;
    private final Jwt jeton;

    public CurrentUserAuthentication(CurrentUser utilisateur, Jwt jeton) {
        super(List.of(new SimpleGrantedAuthority(utilisateur.role().name())));
        this.utilisateur = utilisateur;
        this.jeton = jeton;
        setAuthenticated(true);
    }

    @Override
    public CurrentUser getPrincipal() {
        return utilisateur;
    }

    @Override
    public Jwt getCredentials() {
        return jeton;
    }

    @Override
    public String getName() {
        return utilisateur.email();
    }
}
