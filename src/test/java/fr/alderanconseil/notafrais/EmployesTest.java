package fr.alderanconseil.notafrais;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EmployesTest extends BaseTest {

    @Test
    @DisplayName("GET /employes renvoie les 8 employés du seed, triés par nom complet")
    void lister_tousLesEmployesTries() throws Exception {
        // Action et vérification
        mvc.perform(get("/employes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(8)))
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].libelle").value("Adam Faure"))
                .andExpect(jsonPath("$[7].libelle").value("Nathan Girard"));
    }
}
