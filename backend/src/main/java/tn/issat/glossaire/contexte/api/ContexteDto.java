package tn.issat.glossaire.contexte.api;

import tn.issat.glossaire.contexte.domain.Contexte;

/**
 * Le JSON "Contexte" du contrat (Partie 1, section 7.2).
 * Il sert dans les deux sens : ce que le frontend envoie pour creer, et ce que l'API renvoie.
 */
public record ContexteDto(String id, String nom, String description, String typeSousDomaine) {

    // Construit le JSON a partir d'un Contexte du domaine.
    public static ContexteDto depuis(Contexte contexte) {
        return new ContexteDto(
                contexte.getCode().valeur(),
                contexte.getNom(),
                contexte.getDescription(),
                contexte.getType().name());
    }
}
