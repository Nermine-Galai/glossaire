package tn.issat.glossaire.contexte.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Ligne de la table contexte du contrat (Partie 1, section 7.3). */
@Entity
@Table(name = "contexte")
public class ContexteJpa {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "nom", length = 100, nullable = false)
    private String nom;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "type_sous_domaine", length = 20, nullable = false)
    private String typeSousDomaine;

    protected ContexteJpa() {
    }

    public ContexteJpa(String id, String nom, String description, String typeSousDomaine) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.typeSousDomaine = typeSousDomaine;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public String getTypeSousDomaine() {
        return typeSousDomaine;
    }
}
