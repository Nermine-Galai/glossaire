package tn.issat.glossaire.evenement.infrastructure;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import tn.issat.glossaire.evenement.domain.EvenementDomaine;
import tn.issat.glossaire.terme.domain.DetecteurHomonymes;
import tn.issat.glossaire.terme.domain.Terme;
import tn.issat.glossaire.terme.domain.TermeRepository;

/** Policy de l'Event Storming : quand un terme est propose, alors on verifie les homonymes. */
@Component
public class PolitiqueHomonymes {

    private static final Logger log = LoggerFactory.getLogger(PolitiqueHomonymes.class);

    private TermeRepository repository;
    private DetecteurHomonymes detecteur;

    public PolitiqueHomonymes(TermeRepository repository) {
        this.repository = repository;
        this.detecteur = new DetecteurHomonymes(repository);
    }

    // Spring appelle cette methode chaque fois qu'un evenement du domaine est publie.
    @EventListener
    public void quandEvenement(EvenementDomaine evenement) {
        // Cette policy ne reagit qu'a l'evenement TermePropose.
        if (!evenement.getType().equals(EvenementDomaine.TERME_PROPOSE)) {
            return;
        }

        Optional<Terme> resultat = repository.findById(evenement.getTermeId());
        if (resultat.isEmpty()) {
            return;
        }
        Terme terme = resultat.get();

        List<Terme> homonymes = detecteur.detecter(terme);
        if (homonymes.isEmpty()) {
            return;
        }

        String contextes = "";
        for (Terme homonyme : homonymes) {
            if (!contextes.isEmpty()) {
                contextes = contextes + ", ";
            }
            contextes = contextes + homonyme.getContexteId().valeur();
        }
        log.warn("Le terme '{}' ({}) existe aussi dans : {}",
                terme.getNom().valeur(), terme.getContexteId().valeur(), contextes);
    }
}
