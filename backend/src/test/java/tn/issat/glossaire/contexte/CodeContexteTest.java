package tn.issat.glossaire.contexte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

import tn.issat.glossaire.contexte.domain.CodeContexte;
import tn.issat.glossaire.contexte.domain.ContexteException;

/** Regle RC1 : code du contexte = 2 a 30 lettres minuscules ou tirets. Test sans Spring. */
class CodeContexteTest {

    @Test
    void rc1_unCodeValideEstAccepte() {
        assertEquals("delivery", new CodeContexte("delivery").valeur());
        assertEquals("customer-logistics", new CodeContexte("customer-logistics").valeur());
        assertEquals("ab", new CodeContexte("ab").valeur());
        assertEquals(30, new CodeContexte("a".repeat(30)).valeur().length());
    }

    @Test
    void rc1_unCodeTropCourtOuTropLongEstRefuse() {
        verifierCodeRefuse(null);
        verifierCodeRefuse("");
        verifierCodeRefuse("a");
        verifierCodeRefuse("a".repeat(31));
    }

    @Test
    void rc1_unCodeAvecMajusculeChiffreOuSymboleEstRefuse() {
        verifierCodeRefuse("Delivery");
        verifierCodeRefuse("Delivery!");
        verifierCodeRefuse("billing 2");
        verifierCodeRefuse("billing_2");
        verifierCodeRefuse("facturation9");
    }

    @Test
    void deuxCodesDeMemeValeurSontEgaux() {
        assertEquals(new CodeContexte("billing"), new CodeContexte("billing"));
    }

    private void verifierCodeRefuse(String code) {
        try {
            new CodeContexte(code);
            fail("Le code '" + code + "' aurait du etre refuse");
        } catch (ContexteException erreur) {
            assertEquals("CODE_CONTEXTE_INVALIDE", erreur.getCode());
        }
    }
}
