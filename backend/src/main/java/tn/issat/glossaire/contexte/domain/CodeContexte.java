package tn.issat.glossaire.contexte.domain;

/** Objet valeur : le code d'un contexte, par exemple "delivery" (regle RC1). */
public record CodeContexte(String valeur) {

    // Ce constructeur s'execute a chaque "new CodeContexte(...)".
    public CodeContexte {
        if (valeur == null) {
            throw new ContexteException("CODE_CONTEXTE_INVALIDE");
        }

        // RC1 : 2 a 30 caracteres
        if (valeur.length() < 2 || valeur.length() > 30) {
            throw new ContexteException("CODE_CONTEXTE_INVALIDE");
        }

        // RC1 : seulement des lettres minuscules (a-z) ou des tirets
        for (int i = 0; i < valeur.length(); i++) {
            char c = valeur.charAt(i);
            boolean autorise = (c >= 'a' && c <= 'z') || c == '-';
            if (!autorise) {
                throw new ContexteException("CODE_CONTEXTE_INVALIDE");
            }
        }
    }
}
