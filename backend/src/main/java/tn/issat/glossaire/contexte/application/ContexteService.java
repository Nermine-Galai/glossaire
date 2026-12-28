package tn.issat.glossaire.contexte.application;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.issat.glossaire.contexte.domain.CodeContexte;
import tn.issat.glossaire.contexte.domain.Contexte;
import tn.issat.glossaire.contexte.domain.ContexteException;
import tn.issat.glossaire.contexte.domain.ContexteRepository;
import tn.issat.glossaire.contexte.domain.TypeSousDomaine;

/** Les cas d'utilisation du module contexte : creer, lister, trouver. */
@Service
@Transactional
public class ContexteService {

    private ContexteRepository repository;

    public ContexteService(ContexteRepository repository) {
        this.repository = repository;
    }

    public Contexte creer(String code, String nom, String description, String type) {
        // RC1 : le code se verifie lui-meme.
        CodeContexte codeContexte = new CodeContexte(code);

        // RC2 : le code est unique.
        if (repository.existe(codeContexte)) {
            throw new ContexteException("CONTEXTE_DEJA_EXISTANT");
        }

        // RC3 : nom et type sont verifies par le type et par la factory.
        TypeSousDomaine typeSousDomaine = TypeSousDomaine.depuis(type);
        Contexte contexte = Contexte.creer(codeContexte, nom, description, typeSousDomaine);

        repository.sauvegarder(contexte);
        return contexte;
    }

    @Transactional(readOnly = true)
    public List<Contexte> lister() {
        return repository.lister();
    }

    @Transactional(readOnly = true)
    public Contexte trouver(String code) {
        // Un code qui n'est pas valide ne peut correspondre a aucun contexte.
        CodeContexte codeContexte;
        try {
            codeContexte = new CodeContexte(code);
        } catch (ContexteException erreur) {
            throw new ContexteException("CONTEXTE_INTROUVABLE");
        }

        Optional<Contexte> resultat = repository.trouver(codeContexte);
        if (resultat.isEmpty()) {
            throw new ContexteException("CONTEXTE_INTROUVABLE");
        }
        return resultat.get();
    }
}
