package tn.issat.glossaire.contexte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import tn.issat.glossaire.contexte.domain.CodeContexte;
import tn.issat.glossaire.contexte.domain.Contexte;
import tn.issat.glossaire.contexte.domain.ContexteException;
import tn.issat.glossaire.contexte.domain.TypeSousDomaine;

/** Regle RC3 : nom de 2 a 100 caracteres, type de sous-domaine obligatoire. Test sans Spring. */
class ContexteTest {

    private static final CodeContexte DELIVERY = new CodeContexte("delivery");

    @Test
    void laFactoryCreeUnContexteValide() {
        Contexte contexte = Contexte.creer(DELIVERY, "  Delivery ", " Acheminement du cargo ", TypeSousDomaine.CORE);

        assertEquals(DELIVERY, contexte.code());
        assertEquals("Delivery", contexte.nom());
        assertEquals("Acheminement du cargo", contexte.description());
        assertEquals(TypeSousDomaine.CORE, contexte.type());
        assertTrue(contexte.estCore());
    }

    @Test
    void laDescriptionEstFacultative() {
        Contexte contexte = Contexte.creer(DELIVERY, "Delivery", "   ", TypeSousDomaine.SUPPORTING);

        assertNull(contexte.description());
        assertFalse(contexte.estCore());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "A", "   B   "})
    void unNomTropCourtEstRefuse(String nom) {
        assertContexteInvalide(() -> Contexte.creer(DELIVERY, nom, null, TypeSousDomaine.CORE));
    }

    @Test
    void unNomDePlusDeCentCaracteresEstRefuse() {
        assertContexteInvalide(() -> Contexte.creer(DELIVERY, "x".repeat(101), null, TypeSousDomaine.CORE));
        assertEquals(100, Contexte.creer(DELIVERY, "x".repeat(100), null, TypeSousDomaine.CORE).nom().length());
    }

    @Test
    void leTypeDeSousDomaineEstObligatoire() {
        assertContexteInvalide(() -> Contexte.creer(DELIVERY, "Delivery", null, null));
        assertContexteInvalide(() -> TypeSousDomaine.depuis(null));
        assertContexteInvalide(() -> TypeSousDomaine.depuis("IMPORTANT"));
        assertEquals(TypeSousDomaine.GENERIC, TypeSousDomaine.depuis("GENERIC"));
    }

    @Test
    void uneDescriptionDePlusDeCinqCentsCaracteresEstRefusee() {
        assertContexteInvalide(() -> Contexte.creer(DELIVERY, "Delivery", "x".repeat(501), TypeSousDomaine.CORE));
    }

    private static void assertContexteInvalide(Runnable action) {
        ContexteException erreur = assertThrows(ContexteException.class, action::run);
        assertEquals("CONTEXTE_INVALIDE", erreur.code());
    }
}
