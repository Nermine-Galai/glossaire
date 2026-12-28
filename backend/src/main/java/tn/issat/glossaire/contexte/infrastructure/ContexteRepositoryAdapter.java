package tn.issat.glossaire.contexte.infrastructure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import tn.issat.glossaire.contexte.domain.CodeContexte;
import tn.issat.glossaire.contexte.domain.Contexte;
import tn.issat.glossaire.contexte.domain.ContexteRepository;
import tn.issat.glossaire.contexte.domain.TypeSousDomaine;

/** Tient la promesse ContexteRepository du domaine, avec Spring Data JPA. */
@Repository
public class ContexteRepositoryAdapter implements ContexteRepository {

    private ContexteJpaRepository jpa;

    public ContexteRepositoryAdapter(ContexteJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void sauvegarder(Contexte contexte) {
        ContexteJpa ligne = new ContexteJpa(
                contexte.getCode().valeur(),
                contexte.getNom(),
                contexte.getDescription(),
                contexte.getType().name());
        jpa.save(ligne);
    }

    @Override
    public Optional<Contexte> trouver(CodeContexte code) {
        Optional<ContexteJpa> ligne = jpa.findById(code.valeur());
        if (ligne.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(versDomaine(ligne.get()));
    }

    @Override
    public List<Contexte> lister() {
        List<Contexte> resultat = new ArrayList<>();
        List<ContexteJpa> lignes = jpa.findAll(Sort.by("id"));
        for (ContexteJpa ligne : lignes) {
            resultat.add(versDomaine(ligne));
        }
        return resultat;
    }

    @Override
    public boolean existe(CodeContexte code) {
        return jpa.existsById(code.valeur());
    }

    // Base de donnees -> domaine
    private Contexte versDomaine(ContexteJpa ligne) {
        return Contexte.creer(
                new CodeContexte(ligne.getId()),
                ligne.getNom(),
                ligne.getDescription(),
                TypeSousDomaine.depuis(ligne.getTypeSousDomaine()));
    }
}
