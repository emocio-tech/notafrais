package fr.alderanconseil.notafrais.security;

import fr.alderanconseil.notafrais.model.entity.AccountEntity;
import fr.alderanconseil.notafrais.repository.AccountRepository;
import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

/**
 * Convertit un jeton JWT valide en {@link CurrentUserAuthentication}, en rechargeant le compte
 * depuis la base : un changement de rôle ou de rattachement fait par l'administrateur s'applique
 * dès la requête suivante, sans attendre l'expiration du jeton.
 */
@Component
public class CurrentUserAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final AccountRepository comptes;
    private final EmployeeRepository employes;

    public CurrentUserAuthenticationConverter(AccountRepository comptes, EmployeeRepository employes) {
        this.comptes = comptes;
        this.employes = employes;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jeton) {
        AccountEntity compte = comptes.findByEmail(jeton.getSubject())
                .orElseThrow(() -> new InvalidBearerTokenException("Ce compte n'existe plus."));
        String nom = compte.getEmployeId() == null ? compte.getEmail()
                : employes.recupererNomComplet(compte.getEmployeId()).orElse(compte.getEmail());
        CurrentUser utilisateur = new CurrentUser(compte.getId(), compte.getEmail(), compte.getRole(),
                compte.getEmployeId(), nom);
        return new CurrentUserAuthentication(utilisateur, jeton);
    }
}
