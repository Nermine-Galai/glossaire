package tn.issat.glossaire.terme.api;

import java.util.List;

/**
 * Le JSON envoye par le frontend pour creer (POST) ou modifier (PUT) un terme.
 * Pour une modification, seuls definition, exemples et synonymes sont utilises.
 */
public record TermeRequest(
        String nom,
        String definition,
        String contexteId,
        List<String> exemples,
        List<String> synonymes) {
}