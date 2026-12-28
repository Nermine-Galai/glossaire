package tn.issat.glossaire.contexte.domain;

/** Type de sous-domaine d'un contexte (distillation, slide 19 du cours). */
public enum TypeSousDomaine {
    CORE, SUPPORTING, GENERIC;

    /** Traduit le texte recu de l'exterieur. Un type absent ou inconnu viole la regle RC3. */
    public static TypeSousDomaine depuis(String texte) {
        for (TypeSousDomaine type : values())
            if (type.name().equals(texte)) return type;
        throw new ContexteException("CONTEXTE_INVALIDE");
    }
}
