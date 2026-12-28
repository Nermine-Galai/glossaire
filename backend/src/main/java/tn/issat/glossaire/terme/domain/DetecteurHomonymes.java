package tn.issat.glossaire.terme.domain;

import java.util.ArrayList;
import java.util.List;

/** Service du domaine : trouve le meme mot dans les autres contextes. */
public class DetecteurHomonymes {

    private TermeRepository repository;

    public DetecteurHomonymes(TermeRepository repository) {
        this.repository = repository;
    }

    /** Les termes non obsoletes qui portent le meme nom que ce terme, dans un autre contexte. */
    public List<Terme> detecter(Terme terme) {
        List<Terme> homonymes = new ArrayList<>();

        List<Terme> termesDeMemeNom = repository.findByNom(terme.getNom());
        for (Terme autre : termesDeMemeNom) {
            boolean autreContexte = !autre.getContexteId().equals(terme.getContexteId());
            boolean encoreUtilise = autre.getStatut() != StatutTerme.OBSOLETE;

            if (autreContexte && encoreUtilise) {
                homonymes.add(autre);
            }
        }

        return homonymes;
    }
}