package tn.issat.glossaire.consultation;

import java.time.LocalDateTime;

public record VueEvenement(String id, String type, String termeId, LocalDateTime date) {}
