package tn.issat.glossaire.contexte.infrastructure;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import tn.issat.glossaire.contexte.domain.CodeContexte;
import tn.issat.glossaire.contexte.domain.Contexte;
import tn.issat.glossaire.contexte.domain.ContexteRepository;
import tn.issat.glossaire.contexte.domain.TypeSousDomaine;

/** Implemente le repository du domaine avec Spring Data JPA. */
@Repository
public class ContexteRepositoryAdapter implements ContexteRepository {

    private final ContexteJpaRepository jpa;

    public ContexteRepositoryAdapter(ContexteJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void sauvegarder(Contexte contexte) {
        jpa.save(new ContexteJpa(contexte.code().valeur(), contexte.nom(),
                contexte.description(), contexte.type().name()));
    }

    @Override
    public Optional<Contexte> trouver(CodeContexte code) {
        return jpa.findById(code.valeur()).map(this::versDomaine);
    }

    @Override
    public List<Contexte> lister() {
        return jpa.findAll(Sort.by("id")).stream().map(this::versDomaine).toList();
    }

    @Override
    public boolean existe(CodeContexte code) {
        return jpa.existsById(code.valeur());
    }

    private Contexte versDomaine(ContexteJpa ligne) {
        return Contexte.creer(new CodeContexte(ligne.getId()), ligne.getNom(),
                ligne.getDescription(), TypeSousDomaine.depuis(ligne.getTypeSousDomaine()));
    }
}
