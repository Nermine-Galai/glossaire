package tn.issat.glossaire.contexte.domain;

/** Objet valeur : le code d'un contexte (regle RC1). Immuable, il verifie sa propre valeur. */
public record CodeContexte(String valeur) {

    public CodeContexte {
        if (valeur == null || !valeur.matches("[a-z-]{2,30}"))
            throw new ContexteException("CODE_CONTEXTE_INVALIDE");
    }
}
