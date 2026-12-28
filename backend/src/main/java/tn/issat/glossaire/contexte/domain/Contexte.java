package tn.issat.glossaire.contexte.domain;

/**
 * Agregat (racine) du module contexte. Son identite est son code.
 * Un Terme pointe vers un Contexte uniquement par cet identifiant (slide 26).
 */
public class Contexte {

    private CodeContexte code;
    private String nom;
    private String description;
    private TypeSousDomaine type;

    // Constructeur prive : de l'exterieur, on passe par creer(...).
    private Contexte() {
    }

    /** Factory : la seule facon de creer un contexte valide (regle RC3). */
    public static Contexte creer(CodeContexte code, String nom, String description, TypeSousDomaine type) {
        // RC3 : le type de sous-domaine est obligatoire
        if (code == null || type == null) {
            throw new ContexteException("CONTEXTE_INVALIDE");
        }

        // RC3 : nom de 2 a 100 caracteres
        if (nom == null) {
            throw new ContexteException("CONTEXTE_INVALIDE");
        }
        String nomPropre = nom.strip();
        if (nomPropre.length() < 2 || nomPropre.length() > 100) {
            throw new ContexteException("CONTEXTE_INVALIDE");
        }

        // La description est facultative, 500 caracteres au maximum (taille de la colonne).
        String descriptionPropre = null;
        if (description != null && !description.isBlank()) {
            descriptionPropre = description.strip();
            if (descriptionPropre.length() > 500) {
                throw new ContexteException("CONTEXTE_INVALIDE");
            }
        }

        Contexte contexte = new Contexte();
        contexte.code = code;
        contexte.nom = nomPropre;
        contexte.description = descriptionPropre;
        contexte.type = type;
        return contexte;
    }

    public boolean estCore() {
        return type == TypeSousDomaine.CORE;
    }

    public CodeContexte getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public TypeSousDomaine getType() {
        return type;
    }
}
