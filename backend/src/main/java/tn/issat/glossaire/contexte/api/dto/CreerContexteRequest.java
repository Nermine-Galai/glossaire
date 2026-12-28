package tn.issat.glossaire.contexte.api.dto;

/** Corps de POST /api/contextes : meme forme que le JSON "Contexte" du contrat. */
public record CreerContexteRequest(String id, String nom, String description, String typeSousDomaine) {
}
