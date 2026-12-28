package tn.issat.glossaire.contexte.domain;

/** Erreur metier du module Contexte. Elle porte un code d'erreur du contrat (Partie 1, section 5). */
public class ContexteException extends RuntimeException {

    private final String code;

    public ContexteException(String code) {
        super(code);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
