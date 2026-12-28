package tn.issat.glossaire.contexte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import tn.issat.glossaire.contexte.domain.CodeContexte;
import tn.issat.glossaire.contexte.domain.ContexteException;

/** Regle RC1 : code du contexte = 2 a 30 lettres minuscules ou tirets. Test sans Spring. */
class CodeContexteTest {

    @ParameterizedTest
    @ValueSource(strings = {"delivery", "customer-logistics", "ab", "abcdefghijklmnopqrstuvwxyzabcd"})
    void unCodeValideEstAccepte(String valeur) {
        assertEquals(valeur, new CodeContexte(valeur).valeur());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "a", "Delivery!", "Delivery", "billing 2", "billing_2", "facturation9",
            "abcdefghijklmnopqrstuvwxyzabcde"})
    void unCodeInvalideEstRefuse(String valeur) {
        ContexteException erreur = assertThrows(ContexteException.class, () -> new CodeContexte(valeur));
        assertEquals("CODE_CONTEXTE_INVALIDE", erreur.code());
    }

    @Test
    void deuxCodesDeMemeValeurSontEgaux() {
        assertEquals(new CodeContexte("billing"), new CodeContexte("billing"));
    }
}
