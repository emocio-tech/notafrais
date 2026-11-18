package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.model.Role;
import fr.alderanconseil.notafrais.security.JwtCookieFactory;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import tools.jackson.core.type.TypeReference;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Connexion, jetons JWT (cookie et Bearer), déconnexion, CSRF et compte sans accès.
 */
class AuthentificationTest extends BaseTest {

    @Test
    void connecter_identifiantsValides_cookieEtAccueilEmploye() throws Exception {
        // Préparation : Camille Lemoine est employée

        // Action
        var resultat = mvcAnonyme().perform(post("/connexion").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("email", CAMILLE)
                .param("motDePasse", MOT_DE_PASSE_DEMO));

        // Vérification : jeton en cookie HttpOnly, puis ses notes
        resultat.andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"))
                .andExpect(cookie().exists(JwtCookieFactory.NOM))
                .andExpect(cookie().httpOnly(JwtCookieFactory.NOM, true));
    }

    @Test
    void connecter_rh_accueilSurLesNotesAValider() throws Exception {
        // Préparation : Hugo Marchand est RH, l'email est saisi avec des majuscules
        String email = HUGO_RH.toUpperCase();

        // Action
        var resultat = mvcAnonyme().perform(post("/connexion").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("email", email)
                .param("motDePasse", MOT_DE_PASSE_DEMO));

        // Vérification
        resultat.andExpect(redirectedUrl("/notes?vue=equipe&status=SOUMISE"));
    }

    @Test
    void connecter_compteSansAcces_accueilEnAttente() throws Exception {
        // Action
        var resultat = mvcAnonyme().perform(post("/connexion").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("email", INVITE)
                .param("motDePasse", MOT_DE_PASSE_DEMO));

        // Vérification
        resultat.andExpect(redirectedUrl("/compte-en-attente"));
    }

    @Test
    void connecter_motDePasseIncorrect() throws Exception {
        // Préparation
        String motDePasseFaux = "pas-le-bon-mot-de-passe";

        // Action
        var resultat = mvcAnonyme().perform(post("/connexion").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .accept(MediaType.TEXT_HTML)
                .param("email", CAMILLE)
                .param("motDePasse", motDePasseFaux));

        // Vérification : la page de connexion est réaffichée, sans jeton
        resultat.andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("Email ou mot de passe incorrect.")))
                .andExpect(cookie().doesNotExist(JwtCookieFactory.NOM));
    }

    @Test
    void liste_anonyme_redirigeVersConnexion() throws Exception {
        // Action et vérification
        mvcAnonyme().perform(get("/notes").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/connexion"));
    }

    @Test
    void listerNotes_apiAnonyme_401() throws Exception {
        // Action et vérification
        mvcAnonyme().perform(get("/notes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erreur").value(containsString("Authentification requise")));
    }

    @Test
    void jeton_puisAppelBearer_notesDeLEmploye() throws Exception {
        // Préparation : jeton délivré par l'API à Camille Lemoine (employé 1)
        String corps = mvcAnonyme().perform(post("/api/auth/token").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", CAMILLE, "motDePasse", MOT_DE_PASSE_DEMO))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.expireDans").value(8 * 3600))
                .andReturn().getResponse().getContentAsString();
        String jeton = json.readTree(corps).get("token").asString();

        // Action
        String liste = mvcAnonyme().perform(get("/notes").header(HttpHeaders.AUTHORIZATION, "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification : uniquement ses notes
        List<Map<String, Object>> notes = json.readValue(liste, new TypeReference<>() {
        });
        assertFalse(notes.isEmpty());
        assertTrue(notes.stream().allMatch(n -> ((Number) n.get("employeId")).longValue() == 1L));
    }

    @Test
    void jeton_motDePasseIncorrect_401() throws Exception {
        // Action et vérification
        mvcAnonyme().perform(post("/api/auth/token").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", CAMILLE, "motDePasse", "faux"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erreur").value("Email ou mot de passe incorrect."));
    }

    @Test
    void jeton_emailInconnu_401() throws Exception {
        // Action et vérification : même message que pour un mauvais mot de passe
        mvcAnonyme().perform(post("/api/auth/token").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", "inconnu@alderan-conseil.fr",
                                "motDePasse", MOT_DE_PASSE_DEMO))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erreur").value("Email ou mot de passe incorrect."));
    }

    @Test
    void liste_jetonExpire_redirigeEtEffaceLeCookie() throws Exception {
        // Préparation : jeton expiré depuis une heure
        Cookie expire = new Cookie(JwtCookieFactory.NOM,
                jwtService.emettre(CAMILLE, Role.ROLE_EMPLOYEE, Duration.ofHours(-1)));

        // Action
        var resultat = mvcAnonyme().perform(get("/notes").accept(MediaType.TEXT_HTML).cookie(expire));

        // Vérification
        resultat.andExpect(redirectedUrl("/connexion?expiree"))
                .andExpect(cookie().maxAge(JwtCookieFactory.NOM, 0));
    }

    @Test
    void listerNotes_jetonFalsifie_401() throws Exception {
        // Préparation : signature modifiée
        String jeton = jwtService.emettre(CAMILLE, Role.ROLE_EMPLOYEE);
        String falsifie = jeton.substring(0, jeton.length() - 4) + (jeton.endsWith("AAAA") ? "BBBB" : "AAAA");

        // Action et vérification
        mvcAnonyme().perform(get("/notes").header(HttpHeaders.AUTHORIZATION, "Bearer " + falsifie))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deconnecter_effaceLeCookie() throws Exception {
        // Action
        var resultat = mvcEn(CAMILLE).perform(post("/deconnexion"));

        // Vérification
        resultat.andExpect(redirectedUrl("/connexion?deconnecte"))
                .andExpect(cookie().maxAge(JwtCookieFactory.NOM, 0));
    }

    @Test
    void enregistrerNote_formulaireSansCsrf_403() throws Exception {
        // Préparation : formulaire forgé, sans jeton CSRF, avec le cookie de Camille Lemoine

        // Action et vérification
        mvcSansCsrf(CAMILLE).perform(post("/notes").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("date", "2026-05-15")
                        .param("categorie", "Divers")
                        .param("libelle", "Formulaire forgé")
                        .param("montantHt", "10"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erreur").value(containsString("CSRF")));
    }

    @Test
    void liste_compteSansAcces_redirigeVersCompteEnAttente() throws Exception {
        // Action et vérification : invite@ a le rôle ROLE_USER
        mvcEn(INVITE).perform(get("/notes").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/compte-en-attente"));
    }

    @Test
    void listerNotes_apiCompteSansAcces_403() throws Exception {
        // Action et vérification
        mvcEn(INVITE).perform(get("/notes"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erreur").exists());
    }

    @Test
    void compteEnAttente_pageExplicative() throws Exception {
        // Action et vérification
        mvcEn(INVITE).perform(get("/compte-en-attente").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("n’a pas encore accès aux notes de frais")));
    }

    @Test
    void changerMotDePasse_puisConnexionAvecLeNouveau() throws Exception {
        // Préparation
        String nouveau = "UnNouveauSecret-42";

        // Action
        mvcEn(NATHAN).perform(post("/mon-compte").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("ancienMotDePasse", MOT_DE_PASSE_DEMO)
                        .param("nouveauMotDePasse", nouveau)
                        .param("confirmation", nouveau))
                .andExpect(redirectedUrl("/mon-compte"));

        // Vérification
        mvcAnonyme().perform(post("/api/auth/token").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", NATHAN, "motDePasse", nouveau))))
                .andExpect(status().isOk());
    }

    @Test
    void changerMotDePasse_ancienIncorrect() throws Exception {
        // Action et vérification
        mvcEn(CAMILLE).perform(post("/mon-compte").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .accept(MediaType.TEXT_HTML)
                        .param("ancienMotDePasse", "pas-le-bon")
                        .param("nouveauMotDePasse", "UnNouveauSecret-42")
                        .param("confirmation", "UnNouveauSecret-42"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("L&#39;ancien mot de passe est incorrect.")));
    }
}
