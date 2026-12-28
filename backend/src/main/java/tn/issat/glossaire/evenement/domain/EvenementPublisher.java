package tn.issat.glossaire.evenement.domain;

/** Publie un evenement du domaine. Son implementation est dans la couche infrastructure. */
public interface EvenementPublisher {

    void publier(EvenementDomaine evenement);
}