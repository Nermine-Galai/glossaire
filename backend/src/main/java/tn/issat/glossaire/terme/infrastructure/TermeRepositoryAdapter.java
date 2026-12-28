package tn.issat.glossaire.terme.infrastructure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import tn.issat.glossaire.terme.domain.ContexteId;
import tn.issat.glossaire.terme.domain.Definition;
import tn.issat.glossaire.terme.domain.NomTerme;
import tn.issat.glossaire.terme.domain.StatutTerme;
import tn.issat.glossaire.terme.domain.Terme;
import tn.issat.glossaire.terme.domain.TermeRepository;

/** Tient la promesse TermeRepository du domaine, avec Spring Data JPA. */
@Repository
@Transactional
public class TermeRepositoryAdapter implements TermeRepository {

    private TermeJpaRepository jpa;

    public TermeRepositoryAdapter(TermeJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(Terme terme) {
        jpa.save(versJpa(terme));
    }

    @Override
    public Optional<Terme> findById(UUID id) {
        Optional<TermeJpa> ligne = jpa.findById(id);
        if (ligne.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(versDomaine(ligne.get()));
    }

    @Override
    public List<Terme> findAll(ContexteId contexteId, StatutTerme statut, String recherche) {
        List<Terme> resultat = new ArrayList<>();

        // On lit tous les termes, tries par nom, puis on garde ceux qui passent les filtres.
        List<TermeJpa> lignes = jpa.findAll(Sort.by("nom"));
        for (TermeJpa ligne : lignes) {
            if (contexteId != null && !ligne.getContexteId().equals(contexteId.valeur())) {
                continue; // pas le bon contexte : on passe au suivant
            }
            if (statut != null && !ligne.getStatut().equals(statut.name())) {
                continue; // pas le bon statut
            }
            if (recherche != null && !ligne.getNom().toLowerCase().contains(recherche.toLowerCase())) {
                continue; // le nom ne contient pas le texte cherche
            }
            resultat.add(versDomaine(ligne));
        }

        return resultat;
    }

    @Override
    public List<Terme> findByNom(NomTerme nom) {
        List<Terme> resultat = new ArrayList<>();
        List<TermeJpa> lignes = jpa.findByNomIgnoreCase(nom.valeur());
        for (TermeJpa ligne : lignes) {
            resultat.add(versDomaine(ligne));
        }
        return resultat;
    }

    @Override
    public boolean existsByNomAndContexte(NomTerme nom, ContexteId contexteId) {
        return jpa.existsByNomIgnoreCaseAndContexteId(nom.valeur(), contexteId.valeur());
    }

    @Override
    public void delete(Terme terme) {
        jpa.deleteById(terme.getId());
    }

    // ----- Conversions entre le domaine (Terme) et la base de donnees (TermeJpa) -----

    private TermeJpa versJpa(Terme terme) {
        TermeJpa ligne = new TermeJpa();
        ligne.setId(terme.getId());
        ligne.setNom(terme.getNom().valeur());
        ligne.setDefinition(terme.getDefinition().valeur());
        ligne.setContexteId(terme.getContexteId().valeur());
        ligne.setStatut(terme.getStatut().name());
        ligne.setDateCreation(terme.getDateCreation());
        ligne.setDateModification(terme.getDateModification());
        ligne.setExemples(terme.getExemples());
        ligne.setSynonymes(terme.getSynonymes());
        return ligne;
    }

    private Terme versDomaine(TermeJpa ligne) {
        return Terme.reconstituer(
                ligne.getId(),
                new NomTerme(ligne.getNom()),
                new Definition(ligne.getDefinition()),
                new ContexteId(ligne.getContexteId()),
                ligne.getExemples(),
                ligne.getSynonymes(),
                StatutTerme.valueOf(ligne.getStatut()),
                ligne.getDateCreation(),
                ligne.getDateModification());
    }
}
