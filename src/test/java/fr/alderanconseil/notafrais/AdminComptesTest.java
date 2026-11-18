package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.model.Role;
import fr.alderanconseil.notafrais.repository.AccountRepository;
import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Administration des comptes. Comptes de démonstration, dans l'ordre d'insertion : 1 Camille
 * Lemoine, 2 Hugo Marchand (RH), 3 Nathan Girard, 4 Léa Fontaine (RH), ..., 9 administrateur,
 * 10 invité ; le numéro de compte d'un employé est celui de sa fiche.
 */
class AdminComptesTest extends BaseTest {

    @Autowired
    private AccountRepository comptes;

    @Autowired
    private EmployeeRepository employes;

    private ResultActions modifier(long compteId, String role, String employeId, String rhId) throws Exception {
        return mvc.perform(post("/admin/comptes/" + compteId).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .accept(MediaType.TEXT_HTML)
                .param("role", role)
                .param("employeId", employeId)
                .param("rhId", rhId));
    }

    @Test
    void comptes_pageAdministrateur() throws Exception {
        // Action et vérification
        mvc.perform(get("/admin/comptes").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("hugo.marchand@alderan-conseil.fr")))
                .andExpect(content().string(containsString("Créer un compte")));
    }

    @Test
    void comptes_rh_accesRefuse() throws Exception {
        // Action et vérification : page d'accès refusé, en 403
        mvcEn(HUGO_RH).perform(get("/admin/comptes").accept(MediaType.TEXT_HTML))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"));
    }

    @Test
    void creer_compteSansAcces_puisConnexion() throws Exception {
        // Préparation
        String email = "nouvelle.recrue@alderan-conseil.fr";
        String motDePasse = "Bienvenue-2026";

        // Action
        mvc.perform(post("/admin/comptes").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", email)
                        .param("motDePasse", motDePasse)
                        .param("role", "ROLE_USER")
                        .param("employeId", "")
                        .param("rhId", ""))
                .andExpect(redirectedUrl("/admin/comptes"));

        // Vérification : le compte se connecte, sans accès aux notes
        assertEquals(Role.ROLE_USER, comptes.findByEmail(email).orElseThrow().getRole());
        mvcAnonyme().perform(post("/connexion").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", email)
                        .param("motDePasse", motDePasse))
                .andExpect(redirectedUrl("/compte-en-attente"));
    }

    @Test
    void creer_emailDejaUtilise() throws Exception {
        // Action et vérification
        mvc.perform(post("/admin/comptes").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .accept(MediaType.TEXT_HTML)
                        .param("email", CAMILLE)
                        .param("motDePasse", "UnMotDePasse-42")
                        .param("role", "ROLE_USER"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Un compte existe déjà pour " + CAMILLE)));
    }

    @Test
    void creer_compteEmployeSansFiche() throws Exception {
        // Action et vérification
        mvc.perform(post("/admin/comptes").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .accept(MediaType.TEXT_HTML)
                        .param("email", "sans.fiche@alderan-conseil.fr")
                        .param("motDePasse", "UnMotDePasse-42")
                        .param("role", "ROLE_EMPLOYEE"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("doit être lié à une fiche employé")));
    }

    @Test
    void creer_ficheDejaLiee() throws Exception {
        // Action et vérification : la fiche 1 est celle du compte de Camille Lemoine
        mvc.perform(post("/admin/comptes").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .accept(MediaType.TEXT_HTML)
                        .param("email", "doublon@alderan-conseil.fr")
                        .param("motDePasse", "UnMotDePasse-42")
                        .param("role", "ROLE_EMPLOYEE")
                        .param("employeId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("déjà liée au compte " + CAMILLE)));
    }

    @Test
    void creer_motDePasseTropCourt() throws Exception {
        // Action et vérification
        mvc.perform(post("/admin/comptes").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .accept(MediaType.TEXT_HTML)
                        .param("email", "court@alderan-conseil.fr")
                        .param("motDePasse", "court")
                        .param("role", "ROLE_USER"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("au moins 10 caractères")));
    }

    @Test
    void modifier_rattacherAUnAutreRh() throws Exception {
        // Préparation : Nathan Girard (compte et fiche 3) passe de Hugo Marchand à Léa Fontaine (4)

        // Action
        modifier(3, "ROLE_EMPLOYEE", "3", "4")
                .andExpect(redirectedUrl("/admin/comptes"));

        // Vérification
        assertEquals(Optional.of(4L), employes.recupererRhId(3));
    }

    @Test
    void modifier_rhDeLuiMeme() throws Exception {
        // Action et vérification : Hugo Marchand (2) choisi comme son propre RH
        modifier(2, "ROLE_RH", "2", "2")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ne peut pas être son propre RH")));
    }

    @Test
    void modifier_rhSansLeRoleRh() throws Exception {
        // Action et vérification : Camille Lemoine (1) n'est pas RH
        modifier(5, "ROLE_EMPLOYEE", "5", "1")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("doit avoir un compte avec le rôle RH")));
    }

    @Test
    void modifier_retrograderUnRhAvecEquipe() throws Exception {
        // Action et vérification : Léa Fontaine (4) a encore des employés rattachés
        modifier(4, "ROLE_EMPLOYEE", "4", "2")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Léa Fontaine a encore")))
                .andExpect(content().string(containsString("rattachez-les à un autre RH")));
    }

    @Test
    void modifier_administrateurSeRetire() throws Exception {
        // Action et vérification : compte 9, l'administrateur connecté
        modifier(9, "ROLE_RH", "", "")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("votre propre rôle d&#39;administrateur")));
    }

    @Test
    void modifier_retraitDuRole_effetImmediat() throws Exception {
        // Préparation : un jeton émis pour Adam Faure (compte et fiche 7) avant le changement
        var adam = mvcEn("adam.faure@alderan-conseil.fr");

        // Action : il passe en compte sans accès
        modifier(7, "ROLE_USER", "7", "2")
                .andExpect(redirectedUrl("/admin/comptes"));

        // Vérification : son jeton toujours valide ne donne plus accès aux notes
        adam.perform(get("/notes"))
                .andExpect(status().isForbidden());
    }
}
