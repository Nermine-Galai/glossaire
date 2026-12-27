package tn.issat.glossaire.consultation;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Sql({"/consultation/schema.sql", "/consultation/donnees.sql"})
class ConsultationQueryTest {
    @Autowired JdbcTemplate jdbc;

    @Test void cargoDansTroisContextesSansLesObsoletes() {
        var vues = new HomonymesQuery(jdbc).parNom("cargo");
        assertThat(vues).extracting(VueTerme::contexteId).containsExactly("billing", "customer", "delivery");
        var livraison = vues.get(2);
        assertThat(livraison.exemples()).containsExactly("Le cargo part de Tunis.");
        assertThat(livraison.synonymes()).containsExactly("Expédition");
        assertThat(new HomonymesQuery(jdbc).parNom("inconnu")).isEmpty();
    }

    @Test void journalTrieEtFiltrable() {
        var query = new EvenementsQuery(jdbc);
        assertThat(query.lister(null)).extracting(VueEvenement::type)
            .containsExactly("TermePropose", "TermeValide", "TermePropose");
        var historique = query.lister(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        assertThat(historique).extracting(VueEvenement::type).containsExactly("TermeValide", "TermePropose");
        assertThat(historique.get(0).date()).isAfter(historique.get(1).date());
    }

    @Test void endpointsRenvoyentLeContrat() throws Exception {
        var mvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup(
            new HomonymesController(new HomonymesQuery(jdbc)),
            new EvenementsController(new EvenementsQuery(jdbc))).build();
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        var homonymes = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .get("/api/termes/homonymes").param("nom", "Cargo"))
            .andReturn().getResponse();
        assertThat(homonymes.getStatus()).isEqualTo(200);
        var termes = json.readTree(homonymes.getContentAsString());
        assertThat(termes.size()).isEqualTo(3);
        assertThat(termes.get(0).has("exemples")).isTrue();
        assertThat(termes.get(0).has("synonymes")).isTrue();
        assertThat(termes.get(0).has("dateCreation")).isTrue();
        var evenements = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .get("/api/evenements").param("termeId", "00000000-0000-0000-0000-000000000001"))
            .andReturn().getResponse();
        assertThat(evenements.getStatus()).isEqualTo(200);
        assertThat(json.readTree(evenements.getContentAsString()).size()).isEqualTo(2);
    }}
