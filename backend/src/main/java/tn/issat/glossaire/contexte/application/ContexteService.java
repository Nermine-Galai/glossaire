package tn.issat.glossaire.contexte.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.issat.glossaire.contexte.domain.CodeContexte;
import tn.issat.glossaire.contexte.domain.Contexte;
import tn.issat.glossaire.contexte.domain.ContexteException;
import tn.issat.glossaire.contexte.domain.ContexteRepository;
import tn.issat.glossaire.contexte.domain.TypeSousDomaine;

/** Cas d'utilisation du module Contexte : creer, lister, trouver. */
@Service
@Transactional
public class ContexteService {

    private final ContexteRepository repository;

    public ContexteService(ContexteRepository repository) {
        this.repository = repository;
    }

    public Contexte creer(String code, String nom, String description, String type) {
        CodeContexte codeContexte = new CodeContexte(code);                                // RC1
        if (repository.existe(codeContexte))
            throw new ContexteException("CONTEXTE_DEJA_EXISTANT");                         // RC2
        Contexte contexte = Contexte.creer(codeContexte, nom, description,
                TypeSousDomaine.depuis(type));                                             // RC3
        repository.sauvegarder(contexte);
        return contexte;
    }

    @Transactional(readOnly = true)
    public List<Contexte> lister() {
        return repository.lister();
    }

    @Transactional(readOnly = true)
    public Contexte trouver(String code) {
        if (code == null || !code.matches("[a-z-]{2,30}"))
            throw new ContexteException("CONTEXTE_INTROUVABLE");
        return repository.trouver(new CodeContexte(code))
                .orElseThrow(() -> new ContexteException("CONTEXTE_INTROUVABLE"));
    }
}
