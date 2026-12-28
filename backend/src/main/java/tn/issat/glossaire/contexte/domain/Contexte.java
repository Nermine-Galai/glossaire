package tn.issat.glossaire.contexte.domain;

/**
 * Agregat (racine) du module Contexte. Son identite est son code.
 * Un Terme pointe vers un Contexte uniquement par cet identifiant (slide 26).
 */
public class Contexte {

    private final CodeContexte code;
    private final String nom;
    private final String description;
    private final TypeSousDomaine type;

    private Contexte(CodeContexte code, String nom, String description, TypeSousDomaine type) {
        this.code = code;
        this.nom = nom;
        this.description = description;
        this.type = type;
    }

    /** Factory : la seule facon de creer un contexte valide (regle RC3). */
    public static Contexte creer(CodeContexte code, String nom, String description, TypeSousDomaine type) {
        if (code == null || type == null
                || nom == null || nom.strip().length() < 2 || nom.strip().length() > 100
                || (description != null && description.strip().length() > 500))
            throw new ContexteException("CONTEXTE_INVALIDE");
        String texte = description == null || description.isBlank() ? null : description.strip();
        return new Contexte(code, nom.strip(), texte, type);
    }

    public boolean estCore() {
        return type == TypeSousDomaine.CORE;
    }

    public CodeContexte code() {
        return code;
    }

    public String nom() {
        return nom;
    }

    public String description() {
        return description;
    }

    public TypeSousDomaine type() {
        return type;
    }
}
