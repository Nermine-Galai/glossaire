package tn.issat.glossaire.contexte.api.dto;

import tn.issat.glossaire.contexte.domain.Contexte;

/** JSON "Contexte" du contrat (Partie 1, section 7.2). */
public record ContexteResponse(String id, String nom, String description, String typeSousDomaine) {

    public static ContexteResponse depuis(Contexte contexte) {
        return new ContexteResponse(contexte.code().valeur(), contexte.nom(),
                contexte.description(), contexte.type().name());
    }
}
