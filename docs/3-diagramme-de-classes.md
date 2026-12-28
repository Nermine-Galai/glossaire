# 3. Diagramme de classes

*Agrégats, objets valeur, événements, repositories et services (slides 9 et 10). Les noms sont exactement ceux du code.*

```mermaid
classDiagram
    direction LR

    class Terme {
        <<Aggregate Root>>
        -UUID id
        -NomTerme nom
        -Definition definition
        -ContexteId contexteId
        -List~String~ exemples
        -List~String~ synonymes
        -StatutTerme statut
        -LocalDateTime dateCreation
        -LocalDateTime dateModification
        +proposer(nom, definition, contexteId, exemples, synonymes)$ Terme
        +reconstituer(...)$ Terme
        +peutEtreValide() boolean
        +valider()
        +rendreObsolete()
        +modifier(definition, exemples, synonymes)
        +verifierSuppressionPossible()
        +retirerEvenements() List~EvenementDomaine~
    }
    class NomTerme {
        <<Value Object>>
        +String valeur
    }
    class Definition {
        <<Value Object>>
        +String valeur
    }
    class ContexteId {
        <<Value Object>>
        +String valeur
    }
    class StatutTerme {
        <<enumeration>>
        PROPOSE
        VALIDE
        OBSOLETE
    }

    class EvenementDomaine {
        <<Domain Event>>
        -UUID id
        -String type
        -UUID termeId
        -LocalDateTime date
        +termePropose(termeId)$ EvenementDomaine
        +termeValide(termeId)$ EvenementDomaine
        +termeRenduObsolete(termeId)$ EvenementDomaine
    }
    class EvenementPublisher {
        <<interface>>
        +publier(evenement)
    }

    class TermeRepository {
        <<Repository>>
        +save(terme)
        +findById(id) Terme
        +findAll(contexteId, statut, recherche) List~Terme~
        +findByNom(nom) List~Terme~
        +existsByNomAndContexte(nom, contexteId) boolean
        +delete(terme)
    }
    class DetecteurHomonymes {
        <<Domain Service>>
        +detecter(terme) List~Terme~
    }
    class ContexteGateway {
        <<Anticorruption Layer>>
        +existe(contexteId) boolean
    }

    class Contexte {
        <<Aggregate Root>>
        -CodeContexte code
        -String nom
        -String description
        -TypeSousDomaine type
        +creer(code, nom, description, type)$ Contexte
        +estCore() boolean
    }
    class CodeContexte {
        <<Value Object>>
        +String valeur
    }
    class TypeSousDomaine {
        <<enumeration>>
        CORE
        SUPPORTING
        GENERIC
        +depuis(texte)$ TypeSousDomaine
    }
    class ContexteRepository {
        <<Repository>>
        +sauvegarder(contexte)
        +trouver(code) Contexte
        +lister() List~Contexte~
        +existe(code) boolean
    }

    Terme *-- NomTerme
    Terme *-- Definition
    Terme *-- ContexteId
    Terme --> StatutTerme
    Terme ..> EvenementDomaine : enregistre
    EvenementPublisher ..> EvenementDomaine : publie
    TermeRepository ..> Terme
    DetecteurHomonymes ..> TermeRepository
    ContexteGateway ..> ContexteId

    Contexte *-- CodeContexte
    Contexte --> TypeSousDomaine
    ContexteRepository ..> Contexte

    ContexteId ..> Contexte : référence par ID seulement
```

## Comment lire ce diagramme

- **Deux agrégats.** `Terme` (module `terme`, Core) et `Contexte` (module `contexte`, Supporting). Chacun est la racine de son agrégat : ses exemples et ses synonymes ne changent qu'à travers lui.
- **Référence par ID (slide 26).** `Terme` ne contient pas un `Contexte`. Il garde seulement un `ContexteId`. Les deux modules ne s'importent jamais.
- **Objets valeur.** `NomTerme`, `Definition`, `ContexteId` et `CodeContexte` sont immuables et vérifient leur propre valeur à la création.
- **Factories.** `Terme.proposer(...)` et `Contexte.creer(...)` sont les seules façons de créer un nouvel objet valide. `Terme.reconstituer(...)` recharge un terme déjà enregistré, sans créer d'événement.
- **Événements du domaine.** Une seule classe, `EvenementDomaine`. Son `type` vaut TermePropose, TermeValide ou TermeRenduObsolete, et chaque type a sa méthode de création.
- **Repositories.** Les interfaces sont dans le domaine ; leurs implémentations (`TermeRepositoryAdapter`, `ContexteRepositoryAdapter`) sont dans l'infrastructure.
- **Service du domaine.** `DetecteurHomonymes` compare un mot dans plusieurs contextes : aucun `Terme` ne peut le faire seul.
- **Anticorruption Layer.** `ContexteGateway` est la seule porte du module `terme` vers les contextes. Son implémentation, `ContexteGatewayJdbc`, lit la table `contexte`.

## Règles portées par le modèle

| Règle | Où elle est vérifiée |
|---|---|
| R1 nom de 2 à 50 caractères | `NomTerme` |
| R2 définition de 10 à 500 caractères | `Definition` |
| R3 nom unique dans un contexte | `TermeService` avec `TermeRepository` |
| R4 à R7 cycle de vie | `Terme` |
| RC1 code du contexte | `CodeContexte` |
| RC2 code unique | `ContexteService` avec `ContexteRepository` |
| RC3 nom et type obligatoires | `Contexte.creer(...)` et `TypeSousDomaine.depuis(...)` |

## Les classes autour du modèle

Elles ne sont pas dans le diagramme, pour qu'il reste lisible.

| Couche | Module `terme` | Module `evenement` | Module `contexte` |
|---|---|---|---|
| `api` | `TermeController`, `TermeRequest`, `TermeResponse` | | `ContexteController`, `ContexteDto` |
| `application` | `TermeService` | | `ContexteService` |
| `infrastructure` | `TermeJpa`, `TermeJpaRepository`, `TermeRepositoryAdapter`, `ContexteGatewayJdbc` | `EvenementPublisherJdbc`, `PolitiqueHomonymes` | `ContexteJpa`, `ContexteJpaRepository`, `ContexteRepositoryAdapter` |

Le module `consultation` (Read Models) contient `HomonymesController`, `EvenementsController`, `HomonymesQuery`, `EvenementsQuery`, `VueTerme` et `VueEvenement`.
