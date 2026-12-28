package tn.issat.glossaire.terme.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Repository du domaine. Son implementation (JPA) est dans la couche infrastructure. */
public interface TermeRepository {

    void save(Terme terme);

    Optional<Terme> findById(UUID id);

    /** Chaque filtre est facultatif : null veut dire "pas de filtre". */
    List<Terme> findAll(ContexteId contexteId, StatutTerme statut, String recherche);

    List<Terme> findByNom(NomTerme nom);

    boolean existsByNomAndContexte(NomTerme nom, ContexteId contexteId);

    void delete(Terme terme);
}