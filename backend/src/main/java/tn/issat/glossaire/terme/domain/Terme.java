package tn.issat.glossaire.terme.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import tn.issat.glossaire.evenement.domain.EvenementDomaine;

/** Agregat (racine) et entite : un terme du vocabulaire d'un contexte. Il protege les regles R4 a R7. */
public class Terme {

    private UUID id;
    private NomTerme nom;
    private Definition definition;
    private ContexteId contexteId;
    private List<String> exemples = new ArrayList<>();
    private List<String> synonymes = new ArrayList<>();
    private StatutTerme statut;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    private List<EvenementDomaine> evenements = new ArrayList<>();

    // Constructeur prive : de l'exterieur, on passe par proposer(...) ou reconstituer(...).
    private Terme() {
    }

    /** Factory : la seule facon de creer un nouveau terme. Il commence en PROPOSE. */
    public static Terme proposer(NomTerme nom, Definition definition, ContexteId contexteId,
                                 List<String> exemples, List<String> synonymes) {
        Terme terme = new Terme();
        terme.id = UUID.randomUUID();
        terme.nom = nom;
        terme.definition = definition;
        terme.contexteId = contexteId;
        terme.exemples = nettoyer(exemples, 300, "EXEMPLE_INVALIDE");
        terme.synonymes = nettoyer(synonymes, 50, "SYNONYME_INVALIDE");
        terme.statut = StatutTerme.PROPOSE;
        terme.dateCreation = LocalDateTime.now();
        terme.dateModification = terme.dateCreation;

        terme.evenements.add(EvenementDomaine.termePropose(terme.id));
        return terme;
    }

    /** Reconstruit un terme deja enregistre dans la base. Ne cree aucun evenement. */
    public static Terme reconstituer(UUID id, NomTerme nom, Definition definition, ContexteId contexteId,
                                     List<String> exemples, List<String> synonymes, StatutTerme statut,
                                     LocalDateTime dateCreation, LocalDateTime dateModification) {
        Terme terme = new Terme();
        terme.id = id;
        terme.nom = nom;
        terme.definition = definition;
        terme.contexteId = contexteId;
        terme.exemples = new ArrayList<>(exemples);
        terme.synonymes = new ArrayList<>(synonymes);
        terme.statut = statut;
        terme.dateCreation = dateCreation;
        terme.dateModification = dateModification;
        return terme;
    }

    /** Repond a une question sans rien changer. */
    public boolean peutEtreValide() {
        return statut == StatutTerme.PROPOSE && !exemples.isEmpty();
    }

    public void valider() {
        verifierPasObsolete(); // R6

        if (statut != StatutTerme.PROPOSE) {
            throw new DomaineException("TRANSITION_INTERDITE"); // R4
        }
        if (exemples.isEmpty()) {
            throw new DomaineException("EXEMPLE_REQUIS"); // R5
        }

        statut = StatutTerme.VALIDE;
        dateModification = LocalDateTime.now();
        evenements.add(EvenementDomaine.termeValide(id));
    }

    public void rendreObsolete() {
        verifierPasObsolete(); // R6

        statut = StatutTerme.OBSOLETE;
        dateModification = LocalDateTime.now();
        evenements.add(EvenementDomaine.termeRenduObsolete(id));
    }

    public void modifier(Definition nouvelleDefinition, List<String> nouveauxExemples,
                         List<String> nouveauxSynonymes) {
        verifierPasObsolete(); // R6

        // On verifie les deux listes avant de changer quoi que ce soit.
        List<String> exemplesPropres = nettoyer(nouveauxExemples, 300, "EXEMPLE_INVALIDE");
        List<String> synonymesPropres = nettoyer(nouveauxSynonymes, 50, "SYNONYME_INVALIDE");

        definition = nouvelleDefinition;
        exemples = exemplesPropres;
        synonymes = synonymesPropres;
        dateModification = LocalDateTime.now();
    }

    public void verifierSuppressionPossible() {
        if (statut != StatutTerme.PROPOSE) {
            throw new DomaineException("SUPPRESSION_INTERDITE"); // R7
        }
    }

    /** Rend les evenements enregistres, puis vide la liste pour qu'ils ne soient publies qu'une fois. */
    public List<EvenementDomaine> retirerEvenements() {
        List<EvenementDomaine> aPublier = new ArrayList<>(evenements);
        evenements.clear();
        return aPublier;
    }

    private void verifierPasObsolete() {
        if (statut == StatutTerme.OBSOLETE) {
            throw new DomaineException("TERME_OBSOLETE"); // R6
        }
    }

    // Prepare une liste d'exemples ou de synonymes : enleve les espaces autour de chaque texte,
    // ignore les lignes vides, et refuse un texte plus long que la colonne de la base.
    private static List<String> nettoyer(List<String> textes, int longueurMax, String codeErreur) {
        List<String> propres = new ArrayList<>();
        if (textes == null) {
            return propres;
        }
        for (String texte : textes) {
            if (texte == null || texte.isBlank()) {
                continue; // ligne vide : on l'ignore
            }
            String propre = texte.strip();
            if (propre.length() > longueurMax) {
                throw new DomaineException(codeErreur);
            }
            propres.add(propre);
        }
        return propres;
    }

    // ----- Getters (pas de setters : on ne change un terme que par les methodes ci-dessus) -----

    public UUID getId() {
        return id;
    }

    public NomTerme getNom() {
        return nom;
    }

    public Definition getDefinition() {
        return definition;
    }

    public ContexteId getContexteId() {
        return contexteId;
    }

    // On rend une copie : la vraie liste ne peut etre changee que par modifier(...).
    public List<String> getExemples() {
        return new ArrayList<>(exemples);
    }

    public List<String> getSynonymes() {
        return new ArrayList<>(synonymes);
    }

    public StatutTerme getStatut() {
        return statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }
}
