package tn.issat.glossaire.terme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

import tn.issat.glossaire.terme.domain.ContexteId;
import tn.issat.glossaire.terme.domain.Definition;
import tn.issat.glossaire.terme.domain.DomaineException;
import tn.issat.glossaire.terme.domain.NomTerme;

/** Regles R1 et R2 : les objets valeur se verifient eux-memes. Tests sans Spring. */
class ObjetsValeurTest {

    // ----- R1 : nom de 2 a 50 caracteres, lettres, espaces, - et ' seulement -----

    @Test
    void r1_unNomValideEstAccepte() {
        assertEquals("Cargo", new NomTerme("Cargo").valeur());
        assertEquals("Route Specification", new NomTerme("Route Specification").valeur());
        assertEquals("Bon d'enlèvement-express", new NomTerme("Bon d'enlèvement-express").valeur());
    }

    @Test
    void r1_lesEspacesAutourDuNomSontEnleves() {
        assertEquals("Cargo", new NomTerme("  Cargo  ").valeur());
    }

    @Test
    void r1_unNomTropCourtEstRefuse() {
        verifierNomRefuse("C");
        verifierNomRefuse("   ");
        verifierNomRefuse(null);
    }

    @Test
    void r1_unNomTropLongEstRefuse() {
        verifierNomRefuse("a".repeat(51));
        assertEquals(50, new NomTerme("a".repeat(50)).valeur().length());
    }

    @Test
    void r1_unNomAvecUnChiffreOuUnSymboleEstRefuse() {
        verifierNomRefuse("Cargo 2");
        verifierNomRefuse("Cargo!");
        verifierNomRefuse("Cargo_Booked");
    }

    // ----- R2 : definition de 10 a 500 caracteres -----

    @Test
    void r2_uneDefinitionValideEstAcceptee() {
        Definition definition = new Definition("  Expedition a acheminer.  ");
        assertEquals("Expedition a acheminer.", definition.valeur());
    }

    @Test
    void r2_uneDefinitionTropCourteEstRefusee() {
        verifierDefinitionRefusee("Neuf cara");
        assertEquals(10, new Definition("Dix caract").valeur().length());
        verifierDefinitionRefusee(null);
    }

    @Test
    void r2_uneDefinitionTropLongueEstRefusee() {
        verifierDefinitionRefusee("a".repeat(501));
        assertEquals(500, new Definition("a".repeat(500)).valeur().length());
    }

    // ----- ContexteId -----

    @Test
    void unContexteIdVideEstRefuse() {
        try {
            new ContexteId("  ");
            fail("Un identifiant de contexte vide aurait du etre refuse");
        } catch (DomaineException erreur) {
            assertEquals("CONTEXTE_INTROUVABLE", erreur.getCode());
        }
    }

    @Test
    void deuxObjetsValeurDeMemeValeurSontEgaux() {
        assertEquals(new ContexteId("delivery"), new ContexteId("delivery"));
        assertEquals(new NomTerme("Cargo"), new NomTerme("Cargo"));
    }

    // ----- Methodes d'aide -----

    private void verifierNomRefuse(String nom) {
        try {
            new NomTerme(nom);
            fail("Le nom '" + nom + "' aurait du etre refuse");
        } catch (DomaineException erreur) {
            assertEquals("NOM_INVALIDE", erreur.getCode());
        }
    }

    private void verifierDefinitionRefusee(String definition) {
        try {
            new Definition(definition);
            fail("La definition aurait du etre refusee");
        } catch (DomaineException erreur) {
            assertEquals("DEFINITION_INVALIDE", erreur.getCode());
        }
    }
}
