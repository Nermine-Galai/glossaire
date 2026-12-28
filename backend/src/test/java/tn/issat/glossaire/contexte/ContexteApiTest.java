package tn.issat.glossaire.contexte;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** L'API /api/contextes de bout en bout (base H2 en memoire), au format JSON du contrat. */
@SpringBootTest
@AutoConfigureMockMvc
class ContexteApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void creerPuisLireUnContexte() throws Exception {
        creer("{\"id\":\"entreposage\",\"nom\":\"Entreposage\",\"description\":\"Stockage du cargo\",\"typeSousDomaine\":\"SUPPORTING\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("entreposage"))
                .andExpect(jsonPath("$.nom").value("Entreposage"))
                .andExpect(jsonPath("$.description").value("Stockage du cargo"))
                .andExpect(jsonPath("$.typeSousDomaine").value("SUPPORTING"));

        mvc.perform(get("/api/contextes/entreposage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.typeSousDomaine").value("SUPPORTING"));

        mvc.perform(get("/api/contextes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem("entreposage")));
    }

    @Test
    void unCodeInvalideDonne400() throws Exception {
        creer("{\"id\":\"Delivery!\",\"nom\":\"Delivery\",\"typeSousDomaine\":\"CORE\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CODE_CONTEXTE_INVALIDE"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void unTypeAbsentDonne400() throws Exception {
        creer("{\"id\":\"douane\",\"nom\":\"Douane\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CONTEXTE_INVALIDE"));
    }

    @Test
    void leMemeCodeDeuxFoisDonne409() throws Exception {
        String corps = "{\"id\":\"transit\",\"nom\":\"Transit\",\"typeSousDomaine\":\"GENERIC\"}";
        creer(corps).andExpect(status().isCreated());

        creer(corps)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONTEXTE_DEJA_EXISTANT"));
    }

    @Test
    void unContexteInconnuDonne404() throws Exception {
        mvc.perform(get("/api/contextes/inconnu"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CONTEXTE_INTROUVABLE"));
    }

    private ResultActions creer(String corps) throws Exception {
        return mvc.perform(post("/api/contextes").contentType(MediaType.APPLICATION_JSON).content(corps));
    }
}
