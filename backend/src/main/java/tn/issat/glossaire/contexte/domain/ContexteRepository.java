package tn.issat.glossaire.contexte.domain;

import java.util.List;
import java.util.Optional;

/** Repository du domaine. Son implementation (JPA) est dans la couche infrastructure. */
public interface ContexteRepository {

    void sauvegarder(Contexte contexte);

    Optional<Contexte> trouver(CodeContexte code);

    List<Contexte> lister();

    boolean existe(CodeContexte code);
}
