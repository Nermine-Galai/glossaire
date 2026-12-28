package tn.issat.glossaire.terme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import tn.issat.glossaire.evenement.domain.EvenementDomaine;
import tn.issat.glossaire.terme.domain.ContexteId;
import tn.issat.glossaire.terme.domain.Definition;
import tn.issat.glossaire.terme.domain.DomaineException;
import tn.issat.glossaire.terme.domain.NomTerme;
import tn.issat.glossaire.terme.domain.StatutTerme;
import tn.issat.glossaire.terme.domain.Terme;

/** Regles R4 a R7 : le cycle de vie protege par l'agregat Terme. Tests sans Spring. */
class TermeTest {

    // ----- Factory -----

    @Test
    void unNouveauTermeCommenceEnPropose() {
        Terme terme = termeAvecExemple();

        assertNotNull(terme.getId());
        assertEquals(StatutTerme.PROPOSE, terme.getStatut());
        assertEquals("Cargo", terme.getNom().valeur());
        assertEquals("delivery", terme.getContexteId().valeur());
        assertEquals(1, terme.getExemples().size());
        assertEquals(terme.getDateCreation(), terme.getDateModification());
    }

    @Test
    void proposerEnregistreUnEvenementTermePropose() {
        Terme terme = termeAvecExemple();

        List<EvenementDomaine> evenements = terme.retirerEvenements();

        assertEquals(1, evenements.size());
        assertEquals("TermePropose", evenements.get(0).getType());
        assertEquals(terme.getId(), evenements.get(0).getTermeId());
        // Les evenements ne sont rendus qu'une fois.
        assertEquals(0, terme.retirerEvenements().size());
    }

    @Test
    void lesLignesVidesDesExemplesSontIgnorees() {
        List<String> exemples = new ArrayList<>();
        exemples.add("  Le cargo C-102 part de Tunis.  ");
        exemples.add("   ");

        Terme terme = Terme.proposer(new NomTerme("Cargo"), new Definition("Expedition a acheminer."),
                new ContexteId("delivery"), exemples, null);

        assertEquals(1, terme.getExemples().size());
        assertEquals("Le cargo C-102 part de Tunis.", terme.getExemples().get(0));
        assertEquals(0, terme.getSynonymes().size());
    }

    // ----- R4 : seul un terme PROPOSE peut etre valide -----

    @Test
    void r4_unTermeProposeAvecExemplePeutEtreValide() {
        Terme terme = termeAvecExemple();
        terme.retirerEvenements();

        assertTrue(terme.peutEtreValide());
        terme.valider();

        assertEquals(StatutTerme.VALIDE, terme.getStatut());
        List<EvenementDomaine> evenements = terme.retirerEvenements();
        assertEquals(1, evenements.size());
        assertEquals("TermeValide", evenements.get(0).getType());
    }

    @Test
    void r4_unTermeDejaValideNePeutPasEtreValideUneDeuxiemeFois() {
        Terme terme = termeAvecExemple();
        terme.valider();

        assertFalse(terme.peutEtreValide());
        try {
            terme.valider();
            fail("La deuxieme validation aurait du etre refusee");
        } catch (DomaineException erreur) {
            assertEquals("TRANSITION_INTERDITE", erreur.getCode());
        }
    }

    // ----- R5 : il faut au moins un exemple pour valider -----

    @Test
    void r5_unTermeSansExempleNePeutPasEtreValide() {
        Terme terme = termeSansExemple();

        assertFalse(terme.peutEtreValide());
        try {
            terme.valider();
            fail("La validation sans exemple aurait du etre refusee");
        } catch (DomaineException erreur) {
            assertEquals("EXEMPLE_REQUIS", erreur.getCode());
        }
        assertEquals(StatutTerme.PROPOSE, terme.getStatut());
    }

    @Test
    void r5_apresAjoutDunExempleLeTermePeutEtreValide() {
        Terme terme = termeSansExemple();
        List<String> exemples = new ArrayList<>();
        exemples.add("Le cargo C-102 part de Tunis.");

        terme.modifier(new Definition("Expedition a acheminer."), exemples, null);
        terme.valider();

        assertEquals(StatutTerme.VALIDE, terme.getStatut());
    }

    // ----- R6 : un terme OBSOLETE ne peut plus etre modifie ni changer de statut -----

    @Test
    void unTermeProposeOuValidePeutEtreRenduObsolete() {
        Terme propose = termeAvecExemple();
        propose.rendreObsolete();
        assertEquals(StatutTerme.OBSOLETE, propose.getStatut());

        Terme valide = termeAvecExemple();
        valide.valider();
        valide.retirerEvenements();
        valide.rendreObsolete();
        assertEquals(StatutTerme.OBSOLETE, valide.getStatut());
        assertEquals("TermeRenduObsolete", valide.retirerEvenements().get(0).getType());
    }

    @Test
    void r6_unTermeObsoleteNePeutPlusEtreModifie() {
        Terme terme = termeAvecExemple();
        terme.rendreObsolete();

        try {
            terme.modifier(new Definition("Une nouvelle definition."), null, null);
            fail("La modification d'un terme obsolete aurait du etre refusee");
        } catch (DomaineException erreur) {
            assertEquals("TERME_OBSOLETE", erreur.getCode());
        }
        assertEquals("Expedition a acheminer.", terme.getDefinition().valeur());
    }

    @Test
    void r6_unTermeObsoleteNePeutPlusChangerDeStatut() {
        Terme terme = termeAvecExemple();
        terme.rendreObsolete();

        try {
            terme.valider();
            fail("La validation d'un terme obsolete aurait du etre refusee");
        } catch (DomaineException erreur) {
            assertEquals("TERME_OBSOLETE", erreur.getCode());
        }

        try {
            terme.rendreObsolete();
            fail("Rendre obsolete deux fois aurait du etre refuse");
        } catch (DomaineException erreur) {
            assertEquals("TERME_OBSOLETE", erreur.getCode());
        }
    }

    // ----- R7 : seul un terme PROPOSE peut etre supprime -----

    @Test
    void r7_unTermeProposePeutEtreSupprime() {
        Terme terme = termeAvecExemple();

        terme.verifierSuppressionPossible(); // ne lance pas d'erreur
    }

    @Test
    void r7_unTermeValideOuObsoleteNePeutPasEtreSupprime() {
        Terme valide = termeAvecExemple();
        valide.valider();
        try {
            valide.verifierSuppressionPossible();
            fail("La suppression d'un terme valide aurait du etre refusee");
        } catch (DomaineException erreur) {
            assertEquals("SUPPRESSION_INTERDITE", erreur.getCode());
        }

        Terme obsolete = termeAvecExemple();
        obsolete.rendreObsolete();
        try {
            obsolete.verifierSuppressionPossible();
            fail("La suppression d'un terme obsolete aurait du etre refusee");
        } catch (DomaineException erreur) {
            assertEquals("SUPPRESSION_INTERDITE", erreur.getCode());
        }
    }

    // ----- L'agregat protege ses listes -----

    @Test
    void lesExemplesNePeuventEtreChangesQueParLeTerme() {
        Terme terme = termeAvecExemple();

        terme.getExemples().clear(); // on vide seulement une copie

        assertEquals(1, terme.getExemples().size());
    }

    // ----- Methodes d'aide -----

    private Terme termeAvecExemple() {
        List<String> exemples = new ArrayList<>();
        exemples.add("Le cargo C-102 part de Tunis vers Marseille.");
        return Terme.proposer(new NomTerme("Cargo"), new Definition("Expedition a acheminer."),
                new ContexteId("delivery"), exemples, new ArrayList<>());
    }

    private Terme termeSansExemple() {
        return Terme.proposer(new NomTerme("Cargo"), new Definition("Expedition a acheminer."),
                new ContexteId("delivery"), new ArrayList<>(), new ArrayList<>());
    }
}
