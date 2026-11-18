package fr.alderanconseil.notafrais;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SanteTest extends BaseTest {

    @Test
    @DisplayName("GET /sante répond 200 avec le statut ok")
    void verifier_renvoieStatutOk() throws Exception {
        // Action et vérification
        mvc.perform(get("/sante"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ok"));
    }
}
