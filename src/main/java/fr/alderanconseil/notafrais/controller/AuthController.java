package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.dto.LoginRequestDto;
import fr.alderanconseil.notafrais.dto.TokenDto;
import fr.alderanconseil.notafrais.exception.InvalidCredentialsException;
import fr.alderanconseil.notafrais.security.CurrentUser;
import fr.alderanconseil.notafrais.security.JwtCookieFactory;
import fr.alderanconseil.notafrais.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Connexion par formulaire (jeton JWT déposé dans un cookie HttpOnly), déconnexion,
 * et délivrance d'un jeton pour l'API ({@code POST /api/auth/token}).
 */
@Controller
public class AuthController {

    private final AuthService serviceAuth;
    private final JwtCookieFactory cookies;

    public AuthController(AuthService serviceAuth, JwtCookieFactory cookies) {
        this.serviceAuth = serviceAuth;
        this.cookies = cookies;
    }

    @GetMapping("/connexion")
    public String pageConnexion(@AuthenticationPrincipal CurrentUser utilisateur) {
        if (utilisateur != null) {
            return "redirect:" + serviceAuth.pageAccueil(utilisateur.email());
        }
        return "connexion";
    }

    @PostMapping(value = "/connexion", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String connecter(@ModelAttribute LoginRequestDto identifiants, Model model, HttpServletResponse reponse) {
        TokenDto jeton;
        try {
            jeton = serviceAuth.connecter(identifiants);
        } catch (InvalidCredentialsException erreur) {
            model.addAttribute("erreur", erreur.getMessage());
            model.addAttribute("email", identifiants.email());
            reponse.setStatus(HttpStatus.UNAUTHORIZED.value());
            return "connexion";
        }
        reponse.addHeader(HttpHeaders.SET_COOKIE, cookies.creer(jeton.token()).toString());
        return "redirect:" + serviceAuth.pageAccueil(identifiants.email());
    }

    @PostMapping("/deconnexion")
    public String deconnecter(HttpServletResponse reponse) {
        reponse.addHeader(HttpHeaders.SET_COOKIE, cookies.supprimer().toString());
        return "redirect:/connexion?deconnecte";
    }

    /**
     * Jeton JWT pour l'API, à envoyer ensuite en {@code Authorization: Bearer}.
     */
    @PostMapping(value = "/api/auth/token", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public TokenDto jeton(@RequestBody LoginRequestDto identifiants) {
        return serviceAuth.connecter(identifiants);
    }
}
