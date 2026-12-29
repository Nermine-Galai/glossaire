package tn.issat.glossaire.evenement.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tn.issat.glossaire.evenement.domain.EvenementDomaine;

/**
 * Kafka : chaque evenement du domaine est envoye dans le topic "glossaire-evenements".
 * Les autres modules de l'application (Entity, Event, Context Map...) peuvent ecouter ce topic
 * pour savoir qu'un terme a ete propose, valide ou rendu obsolete.
 * Cette classe n'est active que si glossaire.kafka.active=true (profil prod).
 */
@Component
@ConditionalOnProperty(name = "glossaire.kafka.active", havingValue = "true")
public class EvenementKafka {

    public static final String TOPIC = "glossaire-evenements";

    private static final Logger log = LoggerFactory.getLogger(EvenementKafka.class);

    private KafkaTemplate<String, String> kafka;

    public EvenementKafka(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    // PRODUCTEUR : Spring appelle cette methode chaque fois qu'un evenement du domaine est publie.
    @EventListener
    public void envoyer(EvenementDomaine evenement) {
        // Le message est le JSON "Evenement" du contrat (Partie 1, section 7.2).
        String message = "{"
                + "\"id\":\"" + evenement.getId() + "\","
                + "\"type\":\"" + evenement.getType() + "\","
                + "\"termeId\":\"" + evenement.getTermeId() + "\","
                + "\"date\":\"" + evenement.getDate() + "\""
                + "}";

        try {
            // La cle est l'identifiant du terme : les evenements d'un meme terme restent dans l'ordre.
            kafka.send(TOPIC, evenement.getTermeId().toString(), message);
            log.info("Kafka : message envoye dans {} : {}", TOPIC, message);
        } catch (Exception erreur) {
            // Si Kafka est arrete, l'application continue de fonctionner.
            log.warn("Kafka : envoi impossible ({})", erreur.getMessage());
        }
    }

    // CONSOMMATEUR : Kafka appelle cette methode pour chaque message qui arrive dans le topic.
    @KafkaListener(topics = TOPIC)
    public void recevoir(String message) {
        log.info("Kafka : message recu depuis {} : {}", TOPIC, message);
    }
}
