package tn.issat.glossaire.evenement.domain;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Evenement du domaine : un fait important qui vient de se produire sur un terme.
 * Il en existe trois : TermePropose, TermeValide et TermeRenduObsolete.
 */
public class EvenementDomaine {

    public static final String TERME_PROPOSE = "TermePropose";
    public static final String TERME_VALIDE = "TermeValide";
    public static final String TERME_RENDU_OBSOLETE = "TermeRenduObsolete";

    private UUID id;
    private String type;
    private UUID termeId;
    private LocalDateTime date;

    // Constructeur prive : on cree un evenement avec l'une des trois methodes ci-dessous.
    private EvenementDomaine(String type, UUID termeId) {
        this.id = UUID.randomUUID();
        this.type = type;
        this.termeId = termeId;
        this.date = LocalDateTime.now();
    }

    public static EvenementDomaine termePropose(UUID termeId) {
        return new EvenementDomaine(TERME_PROPOSE, termeId);
    }

    public static EvenementDomaine termeValide(UUID termeId) {
        return new EvenementDomaine(TERME_VALIDE, termeId);
    }

    public static EvenementDomaine termeRenduObsolete(UUID termeId) {
        return new EvenementDomaine(TERME_RENDU_OBSOLETE, termeId);
    }

    public UUID getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public UUID getTermeId() {
        return termeId;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
