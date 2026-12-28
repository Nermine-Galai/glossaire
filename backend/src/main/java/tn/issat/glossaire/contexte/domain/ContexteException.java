package tn.issat.glossaire.contexte.domain;

/** Erreur metier du module contexte. Elle porte un code d'erreur du contrat (Partie 1, section 5). */
public class ContexteException extends RuntimeException {

    private String code;

    public ContexteException(String code) {
        super(code);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
