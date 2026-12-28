package tn.issat.glossaire.terme.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.issat.glossaire.evenement.domain.EvenementDomaine;
import tn.issat.glossaire.evenement.domain.EvenementPublisher;
import tn.issat.glossaire.terme.domain.ContexteGateway;
import tn.issat.glossaire.terme.domain.ContexteId;
import tn.issat.glossaire.terme.domain.Definition;
import tn.issat.glossaire.terme.domain.DomaineException;
import tn.issat.glossaire.terme.domain.NomTerme;
import tn.issat.glossaire.terme.domain.StatutTerme;
import tn.issat.glossaire.terme.domain.Terme;
import tn.issat.glossaire.terme.domain.TermeRepository;

/** Les cas d'utilisation du module terme : une methode par action de l'utilisateur. */
@Service
@Transactional
public class TermeService {

    private TermeRepository repository;
    private ContexteGateway contexteGateway;
    private EvenementPublisher evenementPublisher;

    public TermeService(TermeRepository repository, ContexteGateway contexteGateway,
                        EvenementPublisher evenementPublisher) {
        this.repository = repository;
        this.contexteGateway = contexteGateway;
        this.evenementPublisher = evenementPublisher;
    }

    // F1 : creer un terme. Il commence en PROPOSE.
    public Terme proposerTerme(String nom, String definition, String contexteId,
                               List<String> exemples, List<String> synonymes) {
        // 1. On transforme les textes recus en objets valeur (ils se verifient eux-memes : R1, R2).
        NomTerme nomTerme = new NomTerme(nom);
        Definition definitionTerme = new Definition(definition);
        ContexteId contexte = new ContexteId(contexteId);

        // 2. Le contexte doit exister.
        if (!contexteGateway.existe(contexte)) {
            throw new DomaineException("CONTEXTE_INTROUVABLE");
        }

        // 3. R3 : le meme nom ne peut pas exister deux fois dans un contexte.
        if (repository.existsByNomAndContexte(nomTerme, contexte)) {
            throw new DomaineException("TERME_DEJA_EXISTANT");
        }

        // 4. On cree le terme, on l'enregistre, on publie ses evenements.
        Terme terme = Terme.proposer(nomTerme, definitionTerme, contexte, exemples, synonymes);
        repository.save(terme);
        publierEvenements(terme);
        return terme;
    }

    // F3 : modifier la definition, les exemples et les synonymes.
    public Terme modifierTerme(UUID id, String definition, List<String> exemples, List<String> synonymes) {
        Terme terme = trouverTerme(id);
        terme.modifier(new Definition(definition), exemples, synonymes);
        repository.save(terme);
        publierEvenements(terme);
        return terme;
    }

    // F4 : PROPOSE -> VALIDE
    public Terme validerTerme(UUID id) {
        Terme terme = trouverTerme(id);
        terme.valider();
        repository.save(terme);
        publierEvenements(terme);
        return terme;
    }

    // F5 : PROPOSE ou VALIDE -> OBSOLETE
    public Terme rendreObsolete(UUID id) {
        Terme terme = trouverTerme(id);
        terme.rendreObsolete();
        repository.save(terme);
        publierEvenements(terme);
        return terme;
    }

    // F6 : supprimer un terme encore PROPOSE.
    public void supprimerTerme(UUID id) {
        Terme terme = trouverTerme(id);
        terme.verifierSuppressionPossible();
        repository.delete(terme);
    }

    // F2 : lister et rechercher. Chaque filtre peut etre vide.
    @Transactional(readOnly = true)
    public List<Terme> listerTermes(String contexteId, String statut, String recherche) {
        ContexteId filtreContexte = null;
        if (contexteId != null && !contexteId.isBlank()) {
            filtreContexte = new ContexteId(contexteId);
        }

        StatutTerme filtreStatut = null;
        if (statut != null && !statut.isBlank()) {
            filtreStatut = trouverStatut(statut);
            if (filtreStatut == null) {
                // Statut inconnu : aucun terme ne peut correspondre.
                return new ArrayList<>();
            }
        }

        String filtreRecherche = null;
        if (recherche != null && !recherche.isBlank()) {
            filtreRecherche = recherche.strip();
        }

        return repository.findAll(filtreContexte, filtreStatut, filtreRecherche);
    }

    // F3 : voir un terme.
    @Transactional(readOnly = true)
    public Terme trouverTerme(UUID id) {
        Optional<Terme> resultat = repository.findById(id);
        if (resultat.isEmpty()) {
            throw new DomaineException("TERME_INTROUVABLE");
        }
        return resultat.get();
    }

    // ----- Methodes d'aide -----

    // Le terme a note ce qui lui est arrive : on publie chaque evenement.
    private void publierEvenements(Terme terme) {
        List<EvenementDomaine> evenements = terme.retirerEvenements();
        for (EvenementDomaine evenement : evenements) {
            evenementPublisher.publier(evenement);
        }
    }

    // Cherche le statut qui porte ce nom. Rend null s'il n'existe pas.
    private StatutTerme trouverStatut(String texte) {
        for (StatutTerme statut : StatutTerme.values()) {
            if (statut.name().equals(texte.strip())) {
                return statut;
            }
        }
        return null;
    }
}
