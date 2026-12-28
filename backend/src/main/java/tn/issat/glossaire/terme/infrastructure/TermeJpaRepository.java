package tn.issat.glossaire.terme.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data ecrit le code de ces methodes tout seul, a partir de leur nom. */
public interface TermeJpaRepository extends JpaRepository<TermeJpa, UUID> {

    List<TermeJpa> findByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndContexteId(String nom, String contexteId);
}