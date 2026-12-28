package tn.issat.glossaire.contexte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import tn.issat.glossaire.contexte.application.ContexteService;
import tn.issat.glossaire.contexte.domain.CodeContexte;
import tn.issat.glossaire.contexte.domain.Contexte;
import tn.issat.glossaire.contexte.domain.ContexteException;
import tn.issat.glossaire.contexte.domain.ContexteRepository;

/** Regle RC2 : le code du contexte est unique. Test du service avec un repository en memoire. */
class ContexteServiceTest {

    private final ContexteService service = new ContexteService(new RepositoryEnMemoire());

    @Test
    void unCodeNePeutPasEtreUtiliseDeuxFois() {
        service.creer("delivery", "Delivery", "Acheminement du cargo", "CORE");

        ContexteException erreur = assertThrows(ContexteException.class,
                () -> service.creer("delivery", "Livraison", null, "SUPPORTING"));

        assertEquals("CONTEXTE_DEJA_EXISTANT", erreur.code());
        assertEquals(1, service.lister().size());
        assertEquals("Delivery", service.trouver("delivery").nom());
    }

    @Test
    void deuxCodesDifferentsSontAcceptes() {
        service.creer("delivery", "Delivery", null, "CORE");
        service.creer("billing", "Billing", null, "GENERIC");

        assertEquals(2, service.lister().size());
    }

    @Test
    void unContexteRefuseNestPasEnregistre() {
        assertEquals("CODE_CONTEXTE_INVALIDE", codeErreur(() -> service.creer("Delivery!", "Delivery", null, "CORE")));
        assertEquals("CONTEXTE_INVALIDE", codeErreur(() -> service.creer("delivery", "D", null, "CORE")));
        assertEquals("CONTEXTE_INVALIDE", codeErreur(() -> service.creer("delivery", "Delivery", null, null)));
        assertEquals(0, service.lister().size());
    }

    @Test
    void unContexteAbsentEstIntrouvable() {
        assertEquals("CONTEXTE_INTROUVABLE", codeErreur(() -> service.trouver("inconnu")));
        assertEquals("CONTEXTE_INTROUVABLE", codeErreur(() -> service.trouver("Pas Un Code")));
    }

    private static String codeErreur(Runnable action) {
        return assertThrows(ContexteException.class, action::run).code();
    }

    private static class RepositoryEnMemoire implements ContexteRepository {

        private final Map<String, Contexte> contextes = new TreeMap<>();

        @Override
        public void sauvegarder(Contexte contexte) {
            contextes.put(contexte.code().valeur(), contexte);
        }

        @Override
        public Optional<Contexte> trouver(CodeContexte code) {
            return Optional.ofNullable(contextes.get(code.valeur()));
        }

        @Override
        public List<Contexte> lister() {
            return new ArrayList<>(contextes.values());
        }

        @Override
        public boolean existe(CodeContexte code) {
            return contextes.containsKey(code.valeur());
        }
    }
}
