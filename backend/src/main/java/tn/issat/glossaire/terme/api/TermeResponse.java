package tn.issat.glossaire.terme.api;

import java.time.LocalDateTime;
import java.util.List;

import tn.issat.glossaire.terme.domain.Terme;

/** Le JSON "Terme" renvoye par l'API (contrat, Partie 1, section 7.2). */
public record TermeResponse(
        String id,
        String nom,
        String definition,
        List<String> exemples,
        List<String> synonymes,
        String contexteId,
        String statut,
        LocalDateTime dateCreation,
        LocalDateTime dateModification) {

    // Construit la reponse a partir d'un Terme du domaine.
    public static TermeResponse depuis(Terme terme) {
        return new TermeResponse(
                terme.getId().toString(),
                terme.getNom().valeur(),
                terme.getDefinition().valeur(),
                terme.getExemples(),
                terme.getSynonymes(),
                terme.getContexteId().valeur(),
                terme.getStatut().name(),
                terme.getDateCreation(),
                terme.getDateModification());
    }
}