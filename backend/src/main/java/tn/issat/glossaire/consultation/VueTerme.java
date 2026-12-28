package tn.issat.glossaire.consultation;

import java.time.LocalDateTime;
import java.util.List;

public record VueTerme(String id, String nom, String definition,
                       List<String> exemples, List<String> synonymes,
                       String contexteId, String statut,
                       LocalDateTime dateCreation, LocalDateTime dateModification) {}
