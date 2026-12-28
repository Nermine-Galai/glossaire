package tn.issat.glossaire.contexte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import tn.issat.glossaire.contexte.application.ContexteService;
import tn.issat.glossaire.contexte.domain.CodeContexte;
import tn.issat.glossaire.contexte.domain.Contexte;
import tn.issat.glossaire.contexte.domain.ContexteException;
import tn.issat.glossaire.contexte.domain.ContexteRepository;

/** Regle RC2 : le code du contexte est unique. Test du service avec un repository en memoire. */
class ContexteServiceTest {

    private ContexteService service = new ContexteService(new FauxRepository());

    @Test
    void rc2_unCodeNePeutPasEtreUtiliseDeuxFois() {
        service.creer("delivery", "Delivery", "Acheminement du cargo", "CORE");

        try {
            service.creer("delivery", "Livraison", null, "SUPPORTING");
            fail("Le deuxieme contexte avec le meme code aurait du etre refuse");
        } catch (ContexteException erreur) {
            assertEquals("CONTEXTE_DEJA_EXISTANT", erreur.getCode());
        }

        assertEquals(1, service.lister().size());
        assertEquals("Delivery", service.trouver("delivery").getNom());
    }

    @Test
    void rc2_deuxCodesDifferentsSontAcceptes() {
        service.creer("delivery", "Delivery", null, "CORE");
        service.creer("billing", "Billing", null, "GENERIC");

        assertEquals(2, service.lister().size());
    }

    @Test
    void unContexteRefuseNestPasEnregistre() {
        try {
            service.creer("Delivery!", "Delivery", null, "CORE");
            fail("Un code invalide aurait du etre refuse");
        } catch (ContexteException erreur) {
            assertEquals("CODE_CONTEXTE_INVALIDE", erreur.getCode());
        }

        try {
            service.creer("delivery", "Delivery", null, null);
            fail("Un contexte sans type aurait du etre refuse");
        } catch (ContexteException erreur) {
            assertEquals("CONTEXTE_INVALIDE", erreur.getCode());
        }

        assertEquals(0, service.lister().size());
    }

    @Test
    void unContexteAbsentEstIntrouvable() {
        try {
            service.trouver("inconnu");
            fail("Un contexte absent aurait du etre introuvable");
        } catch (ContexteException erreur) {
            assertEquals("CONTEXTE_INTROUVABLE", erreur.getCode());
        }

        try {
            service.trouver("Pas Un Code");
            fail("Un code invalide aurait du etre introuvable");
        } catch (ContexteException erreur) {
            assertEquals("CONTEXTE_INTROUVABLE", erreur.getCode());
        }
    }

    /** Un repository en memoire : il tient la promesse ContexteRepository avec une simple liste. */
    private static class FauxRepository implements ContexteRepository {

        private List<Contexte> contextes = new ArrayList<>();

        @Override
        public void sauvegarder(Contexte contexte) {
            contextes.add(contexte);
        }

        @Override
        public Optional<Contexte> trouver(CodeContexte code) {
            for (Contexte contexte : contextes) {
                if (contexte.getCode().equals(code)) {
                    return Optional.of(contexte);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<Contexte> lister() {
            return contextes;
        }

        @Override
        public boolean existe(CodeContexte code) {
            return trouver(code).isPresent();
        }
    }
}
