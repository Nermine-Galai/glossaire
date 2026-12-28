package tn.issat.glossaire.terme;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

/** L'API /api/termes de bout en bout, avec la base H2 en memoire et le JSON du contrat. */
@SpringBootTest
@AutoConfigureMockMvc
class TermeApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void creerUnTermePuisLeValiderSansExempleDonne409() throws Exception {
        String id = creerTerme("Conteneur", "delivery", "[]");

        mvc.perform(post("/api/termes/" + id + "/valider"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EXEMPLE_REQUIS"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void unTermeCreeRespecteLeJsonDuContrat() throws Exception {
        String corps = "{\"nom\":\"Palette\",\"definition\":\"Support de manutention du cargo.\","
                + "\"exemples\":[\"Dix palettes d'huile d'olive.\"],\"synonymes\":[\"Plateau\"],"
                + "\"contexteId\":\"delivery\"}";

        mvc.perform(post("/api/termes").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nom").value("Palette"))
                .andExpect(jsonPath("$.definition").value("Support de manutention du cargo."))
                .andExpect(jsonPath("$.exemples[0]").value("Dix palettes d'huile d'olive."))
                .andExpect(jsonPath("$.synonymes[0]").value("Plateau"))
                .andExpect(jsonPath("$.contexteId").value("delivery"))
                .andExpect(jsonPath("$.statut").value("PROPOSE"))
                .andExpect(jsonPath("$.dateCreation").isNotEmpty())
                .andExpect(jsonPath("$.dateModification").isNotEmpty());
    }

    // R3 : le meme nom ne peut pas exister deux fois dans un contexte, sans tenir compte des majuscules.
    @Test
    void r3_leMemeNomDeuxFoisDansUnContexteDonne409() throws Exception {
        creerTerme("Entrepot", "delivery", "[]");

        String corps = "{\"nom\":\"ENTREPOT\",\"definition\":\"Lieu de stockage du cargo.\","
                + "\"exemples\":[],\"synonymes\":[],\"contexteId\":\"delivery\"}";
        mvc.perform(post("/api/termes").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("TERME_DEJA_EXISTANT"));
    }

    // Le meme mot peut exister dans deux contextes differents : ce sont des homonymes.
    @Test
    void r3_leMemeNomDansUnAutreContexteEstAccepte() throws Exception {
        creerTerme("Tarif", "delivery", "[]");
        creerTerme("Tarif", "billing", "[]");

        mvc.perform(get("/api/termes?q=tarif"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void uneDonneeInvalideDonne400() throws Exception {
        String nomInvalide = "{\"nom\":\"X\",\"definition\":\"Une definition assez longue.\",\"contexteId\":\"delivery\"}";
        mvc.perform(post("/api/termes").contentType(MediaType.APPLICATION_JSON).content(nomInvalide))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("NOM_INVALIDE"));

        String definitionInvalide = "{\"nom\":\"Quai\",\"definition\":\"Court\",\"contexteId\":\"delivery\"}";
        mvc.perform(post("/api/termes").contentType(MediaType.APPLICATION_JSON).content(definitionInvalide))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DEFINITION_INVALIDE"));
    }

    @Test
    void unContexteOuUnTermeInconnuDonne404() throws Exception {
        String corps = "{\"nom\":\"Quai\",\"definition\":\"Une definition assez longue.\",\"contexteId\":\"inconnu\"}";
        mvc.perform(post("/api/termes").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CONTEXTE_INTROUVABLE"));

        mvc.perform(get("/api/termes/3f6c2a9e-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TERME_INTROUVABLE"));
    }

    @Test
    void leCycleDeVieCompletPublieTroisEvenements() throws Exception {
        String id = creerTerme("Douane", "customer", "[\"Le cargo passe la douane a Marseille.\"]");

        mvc.perform(post("/api/termes/" + id + "/valider"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("VALIDE"));

        // R7 : un terme valide ne peut plus etre supprime.
        mvc.perform(delete("/api/termes/" + id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SUPPRESSION_INTERDITE"));

        mvc.perform(post("/api/termes/" + id + "/obsolete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("OBSOLETE"));

        // R6 : un terme obsolete ne peut plus etre modifie.
        String modification = "{\"definition\":\"Une nouvelle definition.\",\"exemples\":[],\"synonymes\":[]}";
        mvc.perform(put("/api/termes/" + id).contentType(MediaType.APPLICATION_JSON).content(modification))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("TERME_OBSOLETE"));

        // Chaque changement important a ete enregistre dans la table evenement_domaine.
        Integer nombre = jdbc.queryForObject(
                "SELECT COUNT(*) FROM evenement_domaine WHERE terme_id = ?", Integer.class, UUID.fromString(id));
        assertEquals(3, nombre);
    }

    @Test
    void unTermeProposePeutEtreModifiePuisSupprime() throws Exception {
        String id = creerTerme("Bordereau", "billing", "[]");

        String modification = "{\"definition\":\"Document qui accompagne le cargo.\","
                + "\"exemples\":[\"Le bordereau du cargo C-102.\"],\"synonymes\":[\"Bordereau d'envoi\"]}";
        mvc.perform(put("/api/termes/" + id).contentType(MediaType.APPLICATION_JSON).content(modification))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Bordereau"))
                .andExpect(jsonPath("$.definition").value("Document qui accompagne le cargo."))
                .andExpect(jsonPath("$.exemples", hasSize(1)));

        mvc.perform(delete("/api/termes/" + id))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/termes/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void laListePeutEtreFiltreeParContexteEtStatut() throws Exception {
        creerTerme("Manifeste", "booking", "[]");

        mvc.perform(get("/api/termes?contexteId=booking&statut=PROPOSE&q=manif"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Manifeste"));

        mvc.perform(get("/api/termes?contexteId=booking&statut=VALIDE&q=manif"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // Cree un terme par l'API et rend son identifiant.
    private String creerTerme(String nom, String contexteId, String exemplesJson) throws Exception {
        String corps = "{\"nom\":\"" + nom + "\",\"definition\":\"Une definition assez longue.\","
                + "\"exemples\":" + exemplesJson + ",\"synonymes\":[],\"contexteId\":\"" + contexteId + "\"}";

        String reponse = mvc.perform(post("/api/termes").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(reponse, "$.id");
    }
}
