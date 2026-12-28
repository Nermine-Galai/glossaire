package tn.issat.glossaire.terme.domain;

/** Anticorruption Layer : la seule porte du module terme vers les contextes. */
public interface ContexteGateway {

    boolean existe(ContexteId contexteId);
}