package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.dto.LoginRequestDto;
import fr.alderanconseil.notafrais.dto.TokenDto;
import fr.alderanconseil.notafrais.exception.InvalidCredentialsException;
import fr.alderanconseil.notafrais.model.Role;
import fr.alderanconseil.notafrais.model.entity.AccountEntity;
import fr.alderanconseil.notafrais.repository.AccountRepository;
import fr.alderanconseil.notafrais.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

/**
 * Connexion : vérifie l'email et le mot de passe, puis délivre un jeton JWT.
 */
@Service
public class AuthService {

    private static final String IDENTIFIANTS_INCORRECTS = "Email ou mot de passe incorrect.";

    private final AccountRepository comptes;
    private final PasswordEncoder encodeur;
    private final JwtService jwtService;
    /** Empreinte comparée quand l'email est inconnu, pour que la réponse prenne le même temps. */
    private final String empreinteFactice;

    public AuthService(AccountRepository comptes, PasswordEncoder encodeur, JwtService jwtService) {
        this.comptes = comptes;
        this.encodeur = encodeur;
        this.jwtService = jwtService;
        this.empreinteFactice = encodeur.encode("mot-de-passe-factice");
    }

    /**
     * Vérifie les identifiants et délivre un jeton JWT.
     *
     * @throws InvalidCredentialsException si l'email est inconnu ou le mot de passe incorrect
     */
    public TokenDto connecter(LoginRequestDto requete) {
        String motDePasse = requete.motDePasse() == null ? "" : requete.motDePasse();
        Optional<AccountEntity> compte = comptes.findByEmail(normaliser(requete.email()));
        if (compte.isEmpty()) {
            encodeur.matches(motDePasse, empreinteFactice);
            throw new InvalidCredentialsException(IDENTIFIANTS_INCORRECTS);
        }
        if (!encodeur.matches(motDePasse, compte.get().getMotDePasse())) {
            throw new InvalidCredentialsException(IDENTIFIANTS_INCORRECTS);
        }
        String jeton = jwtService.emettre(compte.get().getEmail(), compte.get().getRole());
        return new TokenDto(jeton, "Bearer", jwtService.getDuree().toSeconds());
    }

    /**
     * Page d'accueil après connexion, selon le rôle du compte : les notes de l'équipe à valider
     * pour un RH, ses notes pour un employé, toutes les notes pour l'administrateur, et la page
     * d'attente pour un compte sans accès.
     */
    public String pageAccueil(String email) {
        Role role = comptes.findByEmail(normaliser(email)).map(AccountEntity::getRole).orElse(Role.ROLE_USER);
        return switch (role) {
            case ROLE_USER -> "/compte-en-attente";
            case ROLE_EMPLOYEE, ROLE_ADMIN -> "/notes";
            case ROLE_RH -> "/notes?vue=equipe&status=SOUMISE";
        };
    }

    static String normaliser(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
