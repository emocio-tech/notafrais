package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.model.Role;
import fr.alderanconseil.notafrais.security.JwtCookieFactory;
import fr.alderanconseil.notafrais.security.JwtService;
import jakarta.servlet.http.Cookie;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * Socle commun des tests : base SQLite jetable dans un dossier temporaire, créée et
 * peuplée par les migrations Flyway (db/migration) au démarrage du contexte, plus
 * quelques fabriques de données de test.
 *
 * <p>{@link #mvc} agit en administrateur (jeton JWT réel en cookie, jeton CSRF fourni) :
 * il a toutes les permissions. Pour agir avec un autre compte de démonstration, utiliser
 * {@link #mvcEn(String)} ; sans authentification, {@link #mvcAnonyme()}.
 */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public abstract class BaseTest {

    /** Comptes de démonstration (migration V3), tous avec {@link #MOT_DE_PASSE_DEMO}. */
    protected static final String ADMIN = "admin@alderan-conseil.fr";
    protected static final String INVITE = "invite@alderan-conseil.fr";
    /** Camille Lemoine (employé 1), rattachée à Hugo Marchand. */
    protected static final String CAMILLE = "camille.lemoine@alderan-conseil.fr";
    /** Hugo Marchand (employé 2), RH de 1, 3, 4, 5 et 7, lui-même rattaché à Léa Fontaine. */
    protected static final String HUGO_RH = "hugo.marchand@alderan-conseil.fr";
    /** Léa Fontaine (employé 4), RH de 2, 6 et 8, elle-même rattachée à Hugo Marchand. */
    protected static final String LEA_RH = "lea.fontaine@alderan-conseil.fr";
    /** Nathan Girard (employé 3), rattaché à Hugo Marchand. */
    protected static final String NATHAN = "nathan.girard@alderan-conseil.fr";
    protected static final String MOT_DE_PASSE_DEMO = "NotaFrais2026!";

    @TempDir
    static Path dossierTemporaire;

    @Autowired
    private WebApplicationContext contexte;

    @Autowired
    protected JwtService jwtService;

    /** MockMvc authentifié en administrateur. */
    protected MockMvc mvc;

    protected final JsonMapper json = JsonMapper.builder().build();

    @DynamicPropertySource
    static void proprietesDeTest(DynamicPropertyRegistry registre) {
        registre.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + dossierTemporaire.resolve("notafrais-test.db"));
    }

    @BeforeEach
    void authentifierEnAdministrateur() {
        mvc = mvcEn(ADMIN, Role.ROLE_ADMIN);
    }

    /**
     * MockMvc authentifié avec le compte de démonstration donné (jeton JWT en cookie, CSRF fourni).
     * Le rôle effectif est relu en base à chaque requête : seul l'email compte.
     */
    protected MockMvc mvcEn(String email) {
        return mvcEn(email, Role.ROLE_USER);
    }

    private MockMvc mvcEn(String email, Role role) {
        Cookie jeton = new Cookie(JwtCookieFactory.NOM, jwtService.emettre(email, role));
        return MockMvcBuilders.webAppContextSetup(contexte)
                .apply(springSecurity())
                .defaultRequest(get("/").cookie(jeton).with(csrf()))
                .build();
    }

    /**
     * MockMvc authentifié avec le compte donné, mais sans jeton CSRF (formulaire forgé).
     */
    protected MockMvc mvcSansCsrf(String email) {
        Cookie jeton = new Cookie(JwtCookieFactory.NOM, jwtService.emettre(email, Role.ROLE_USER));
        return MockMvcBuilders.webAppContextSetup(contexte)
                .apply(springSecurity())
                .defaultRequest(get("/").cookie(jeton))
                .build();
    }

    /**
     * MockMvc sans authentification (le jeton CSRF reste fourni).
     */
    protected MockMvc mvcAnonyme() {
        return MockMvcBuilders.webAppContextSetup(contexte)
                .apply(springSecurity())
                .defaultRequest(get("/").with(csrf()))
                .build();
    }

    /**
     * Identifiant d'un employé représentatif présent dans le jeu de données.
     */
    protected long employeType() {
        return 1L;
    }

    /**
     * Charge utile d'une note de restaurant sous le plafond de remboursement.
     */
    protected Map<String, Object> noteRestaurant() {
        Map<String, Object> note = new LinkedHashMap<>();
        note.put("employeId", employeType());
        note.put("date", "2026-05-12");
        note.put("categorie", "Restaurant");
        note.put("libelle", "Déjeuner client");
        note.put("montantHt", 20.00);
        return note;
    }

    /**
     * Charge utile d'une note de transport.
     */
    protected Map<String, Object> noteTransport() {
        Map<String, Object> note = new LinkedHashMap<>();
        note.put("employeId", 3L);
        note.put("date", "2026-05-29");
        note.put("categorie", "Transport");
        note.put("libelle", "Taxi aeroport retour");
        note.put("montantHt", 42.00);
        return note;
    }

    /**
     * Charge utile d'un déplacement en voiture personnelle (indemnité kilométrique) :
     * pas de montant, une distance. L'employé type a un véhicule de 5 CV.
     */
    protected Map<String, Object> noteDeplacementVoiture(double distanceKm) {
        Map<String, Object> note = new LinkedHashMap<>();
        note.put("employeId", employeType());
        note.put("date", "2026-05-15");
        note.put("categorie", "Transport");
        note.put("libelle", "Visite client Massy en voiture");
        note.put("distanceKm", distanceKm);
        return note;
    }
}
