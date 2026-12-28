package tn.issat.glossaire.contexte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

import tn.issat.glossaire.contexte.domain.CodeContexte;
import tn.issat.glossaire.contexte.domain.Contexte;
import tn.issat.glossaire.contexte.domain.ContexteException;
import tn.issat.glossaire.contexte.domain.TypeSousDomaine;

/** Regle RC3 : nom de 2 a 100 caracteres, type de sous-domaine obligatoire. Test sans Spring. */
class ContexteTest {

    private CodeContexte delivery = new CodeContexte("delivery");

    @Test
    void laFactoryCreeUnContexteValide() {
        Contexte contexte = Contexte.creer(delivery, "  Delivery ", " Acheminement du cargo ", TypeSousDomaine.CORE);

        assertEquals(delivery, contexte.getCode());
        assertEquals("Delivery", contexte.getNom());
        assertEquals("Acheminement du cargo", contexte.getDescription());
        assertEquals(TypeSousDomaine.CORE, contexte.getType());
        assertTrue(contexte.estCore());
    }

    @Test
    void laDescriptionEstFacultative() {
        Contexte contexte = Contexte.creer(delivery, "Delivery", "   ", TypeSousDomaine.SUPPORTING);

        assertNull(contexte.getDescription());
        assertFalse(contexte.estCore());
    }

    @Test
    void rc3_unNomTropCourtEstRefuse() {
        verifierContexteRefuse(null, null, TypeSousDomaine.CORE);
        verifierContexteRefuse("", null, TypeSousDomaine.CORE);
        verifierContexteRefuse("A", null, TypeSousDomaine.CORE);
        verifierContexteRefuse("   B   ", null, TypeSousDomaine.CORE);
    }

    @Test
    void rc3_unNomDePlusDeCentCaracteresEstRefuse() {
        verifierContexteRefuse("x".repeat(101), null, TypeSousDomaine.CORE);
        assertEquals(100, Contexte.creer(delivery, "x".repeat(100), null, TypeSousDomaine.CORE).getNom().length());
    }

    @Test
    void rc3_leTypeDeSousDomaineEstObligatoire() {
        verifierContexteRefuse("Delivery", null, null);
    }

    @Test
    void rc3_unTypeInconnuEstRefuse() {
        assertEquals(TypeSousDomaine.GENERIC, TypeSousDomaine.depuis("GENERIC"));

        try {
            TypeSousDomaine.depuis("IMPORTANT");
            fail("Un type inconnu aurait du etre refuse");
        } catch (ContexteException erreur) {
            assertEquals("CONTEXTE_INVALIDE", erreur.getCode());
        }

        try {
            TypeSousDomaine.depuis(null);
            fail("Un type absent aurait du etre refuse");
        } catch (ContexteException erreur) {
            assertEquals("CONTEXTE_INVALIDE", erreur.getCode());
        }
    }

    @Test
    void uneDescriptionDePlusDeCinqCentsCaracteresEstRefusee() {
        verifierContexteRefuse("Delivery", "x".repeat(501), TypeSousDomaine.CORE);
    }

    private void verifierContexteRefuse(String nom, String description, TypeSousDomaine type) {
        try {
            Contexte.creer(delivery, nom, description, type);
            fail("Ce contexte aurait du etre refuse");
        } catch (ContexteException erreur) {
            assertEquals("CONTEXTE_INVALIDE", erreur.getCode());
        }
    }
}
