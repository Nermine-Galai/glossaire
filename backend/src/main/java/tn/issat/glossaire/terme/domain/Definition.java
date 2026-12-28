package tn.issat.glossaire.terme.domain;

/** Objet valeur : la definition d'un terme (regle R2). */
public record Definition(String valeur) {

    public Definition {
        if (valeur == null) {
            throw new DomaineException("DEFINITION_INVALIDE");
        }

        valeur = valeur.strip();

        // R2 : 10 a 500 caracteres
        if (valeur.length() < 10 || valeur.length() > 500) {
            throw new DomaineException("DEFINITION_INVALIDE");
        }
    }
}