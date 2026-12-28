package tn.issat.glossaire.terme.infrastructure;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

/** Une ligne de la table terme (contrat, Partie 1, section 7.3). */
@Entity
@Table(name = "terme")
public class TermeJpa {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "nom", length = 50, nullable = false)
    private String nom;

    @Column(name = "definition", length = 500, nullable = false)
    private String definition;

    @Column(name = "contexte_id", length = 50, nullable = false)
    private String contexteId;

    @Column(name = "statut", length = 20, nullable = false)
    private String statut;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification", nullable = false)
    private LocalDateTime dateModification;

    // Les exemples sont dans une autre table : terme_exemple (terme_id, texte)
    @ElementCollection
    @CollectionTable(name = "terme_exemple", joinColumns = @JoinColumn(name = "terme_id"))
    @Column(name = "texte", length = 300, nullable = false)
    private List<String> exemples = new ArrayList<>();

    // Les synonymes sont dans une autre table : terme_synonyme (terme_id, texte)
    @ElementCollection
    @CollectionTable(name = "terme_synonyme", joinColumns = @JoinColumn(name = "terme_id"))
    @Column(name = "texte", length = 50, nullable = false)
    private List<String> synonymes = new ArrayList<>();

    // JPA a besoin d'un constructeur vide.
    public TermeJpa() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDefinition() {
        return definition;
    }

    public void setDefinition(String definition) {
        this.definition = definition;
    }

    public String getContexteId() {
        return contexteId;
    }

    public void setContexteId(String contexteId) {
        this.contexteId = contexteId;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }

    public List<String> getExemples() {
        return exemples;
    }

    public void setExemples(List<String> exemples) {
        this.exemples = exemples;
    }

    public List<String> getSynonymes() {
        return synonymes;
    }

    public void setSynonymes(List<String> synonymes) {
        this.synonymes = synonymes;
    }
}