package tn.issat.glossaire.terme.domain;

/** Erreur metier. Elle porte un code d'erreur du contrat (Partie 1, section 5). */
public class DomaineException extends RuntimeException {

    private String code;

    public DomaineException(String code) {
        super(code);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}