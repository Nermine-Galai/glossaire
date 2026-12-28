package tn.issat.glossaire.terme;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import tn.issat.glossaire.terme.domain.ContexteId;
import tn.issat.glossaire.terme.domain.Definition;
import tn.issat.glossaire.terme.domain.DetecteurHomonymes;
import tn.issat.glossaire.terme.domain.NomTerme;
import tn.issat.glossaire.terme.domain.StatutTerme;
import tn.issat.glossaire.terme.domain.Terme;
import tn.issat.glossaire.terme.domain.TermeRepository;

/** Service du domaine : le meme mot dans les autres contextes. Test sans Spring ni base de donnees. */
class DetecteurHomonymesTest {

    @Test
    void cargoExisteDansDeuxAutresContextes() {
        Terme cargoDelivery = terme("Cargo", "delivery");
        Terme cargoCustomer = terme("cargo", "customer");
        Terme cargoBilling = terme("Cargo", "billing");
        Terme invoice = terme("Invoice", "billing");

        FauxRepository repository = new FauxRepository();
        repository.save(cargoDelivery);
        repository.save(cargoCustomer);
        repository.save(cargoBilling);
        repository.save(invoice);
        DetecteurHomonymes detecteur = new DetecteurHomonymes(repository);

        List<Terme> homonymes = detecteur.detecter(cargoDelivery);

        assertEquals(2, homonymes.size());
        assertEquals("customer", homonymes.get(0).getContexteId().valeur());
        assertEquals("billing", homonymes.get(1).getContexteId().valeur());
    }

    @Test
    void unTermeObsoleteNestPasUnHomonyme() {
        Terme cargoDelivery = terme("Cargo", "delivery");
        Terme cargoBilling = terme("Cargo", "billing");
        cargoBilling.rendreObsolete();

        FauxRepository repository = new FauxRepository();
        repository.save(cargoDelivery);
        repository.save(cargoBilling);
        DetecteurHomonymes detecteur = new DetecteurHomonymes(repository);

        assertEquals(0, detecteur.detecter(cargoDelivery).size());
    }

    private Terme terme(String nom, String contexte) {
        return Terme.proposer(new NomTerme(nom), new Definition("Une definition assez longue."),
                new ContexteId(contexte), new ArrayList<>(), new ArrayList<>());
    }

    /** Un repository en memoire : il tient la promesse TermeRepository avec une simple liste. */
    private static class FauxRepository implements TermeRepository {

        private List<Terme> termes = new ArrayList<>();

        @Override
        public void save(Terme terme) {
            termes.add(terme);
        }

        @Override
        public List<Terme> findByNom(NomTerme nom) {
            List<Terme> resultat = new ArrayList<>();
            for (Terme terme : termes) {
                if (terme.getNom().valeur().equalsIgnoreCase(nom.valeur())) {
                    resultat.add(terme);
                }
            }
            return resultat;
        }

        // Les methodes ci-dessous ne sont pas utilisees par DetecteurHomonymes.

        @Override
        public Optional<Terme> findById(UUID id) {
            return Optional.empty();
        }

        @Override
        public List<Terme> findAll(ContexteId contexteId, StatutTerme statut, String recherche) {
            return termes;
        }

        @Override
        public boolean existsByNomAndContexte(NomTerme nom, ContexteId contexteId) {
            return false;
        }

        @Override
        public void delete(Terme terme) {
            termes.remove(terme);
        }
    }
}
