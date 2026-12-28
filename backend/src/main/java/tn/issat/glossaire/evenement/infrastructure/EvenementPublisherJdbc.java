package tn.issat.glossaire.evenement.infrastructure;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import tn.issat.glossaire.evenement.domain.EvenementDomaine;
import tn.issat.glossaire.evenement.domain.EvenementPublisher;

/** Tient la promesse EvenementPublisher : enregistre l'evenement, puis l'annonce dans l'application. */
@Component
public class EvenementPublisherJdbc implements EvenementPublisher {

    private JdbcTemplate jdbc;
    private ApplicationEventPublisher spring;

    public EvenementPublisherJdbc(JdbcTemplate jdbc, ApplicationEventPublisher spring) {
        this.jdbc = jdbc;
        this.spring = spring;
    }

    @Override
    public void publier(EvenementDomaine evenement) {
        // 1. On enregistre l'evenement dans la table evenement_domaine (contrat, section 7.3).
        jdbc.update(
                "INSERT INTO evenement_domaine (id, type, terme_id, date) VALUES (?, ?, ?, ?)",
                evenement.getId(),
                evenement.getType(),
                evenement.getTermeId(),
                evenement.getDate());

        // 2. On l'annonce : les classes qui ecoutent (PolitiqueHomonymes) sont prevenues.
        spring.publishEvent(evenement);
    }
}
