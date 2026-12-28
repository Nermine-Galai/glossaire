package tn.issat.glossaire.terme.domain;

/** Objet valeur : le nom d'un terme (regle R1). */
public record NomTerme(String valeur) {

    // Ce constructeur s'execute a chaque "new NomTerme(...)".
    public NomTerme {
        if (valeur == null) {
            throw new DomaineException("NOM_INVALIDE");
        }

        valeur = valeur.strip(); // enleve les espaces au debut et a la fin

        // R1 : 2 a 50 caracteres
        if (valeur.length() < 2 || valeur.length() > 50) {
            throw new DomaineException("NOM_INVALIDE");
        }

        // R1 : seulement des lettres, des espaces, - et '
        for (int i = 0; i < valeur.length(); i++) {
            char c = valeur.charAt(i);
            boolean autorise = Character.isLetter(c) || c == ' ' || c == '-' || c == '\'';
            if (!autorise) {
                throw new DomaineException("NOM_INVALIDE");
            }
        }
    }
}