package tn.issat.glossaire.terme.domain;

/** Objet valeur : l'identifiant du contexte auquel un terme appartient. */
public record ContexteId(String valeur) {

    public ContexteId {
        if (valeur == null) {
            throw new DomaineException("CONTEXTE_INTROUVABLE");
        }

        valeur = valeur.strip();

        if (valeur.isEmpty()) {
            throw new DomaineException("CONTEXTE_INTROUVABLE");
        }
    }
}