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
        -List~Exemple~ exemples
        -List~String~ synonymes
        -StatutTerme statut
        +proposer(nom, definition, contexteId, exemples, synonymes)$ Terme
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
    class Exemple {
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
        +UUID id
        +UUID termeId
        +LocalDateTime date
    }
    class TermePropose
    class TermeValide
    class TermeRenduObsolete

    class TermeRepository {
        <<Repository>>
        +save(terme)
        +findById(id) Terme
        +findAll(filtres) List~Terme~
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
    class EvenementPublisher {
        <<interface>>
        +publier(evenement)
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
    Terme *-- "0..*" Exemple
    Terme *-- ContexteId
    Terme --> StatutTerme
    Terme ..> EvenementDomaine : enregistre
    EvenementDomaine <|-- TermePropose
    EvenementDomaine <|-- TermeValide
    EvenementDomaine <|-- TermeRenduObsolete
    TermeRepository ..> Terme
    DetecteurHomonymes ..> TermeRepository
    EvenementPublisher ..> EvenementDomaine
    ContexteGateway ..> ContexteId

    Contexte *-- CodeContexte
    Contexte --> TypeSousDomaine
    ContexteRepository ..> Contexte

    ContexteId ..> Contexte : référence par ID seulement
```

## Comment lire ce diagramme

- **Deux agrégats.** `Terme` (module `terme`, Core) et `Contexte` (module `contexte`, Supporting). Chacun est la racine de son agrégat : on ne modifie ses objets internes qu'à travers lui.
- **Référence par ID (slide 26).** `Terme` ne contient pas un `Contexte`. Il garde seulement un `ContexteId`. Les deux modules ne s'importent jamais.
- **Objets valeur.** `NomTerme`, `Definition`, `Exemple`, `ContexteId`, `CodeContexte` sont immuables et vérifient leur propre valeur à la création.
- **Factories.** `Terme.proposer(...)` et `Contexte.creer(...)` sont les seules façons de créer un objet valide.
- **Repositories.** Les interfaces sont dans le domaine ; leurs implémentations JPA sont dans l'infrastructure.
- **Service du domaine.** `DetecteurHomonymes` compare un mot dans plusieurs contextes : aucune instance de `Terme` ne peut le faire seule.
- **Anticorruption Layer.** `ContexteGateway` est la seule porte du module `terme` vers les contextes.

## Règles portées par le modèle

| Règle | Où elle est vérifiée |
|---|---|
| R1 nom de 2 à 50 caractères | `NomTerme` |
| R2 définition de 10 à 500 caractères | `Definition` |
| R3 nom unique dans un contexte | `TermeService` avec `TermeRepository` |
| R4 à R7 cycle de vie | `Terme` |
| RC1 code du contexte | `CodeContexte` |
| RC2 code unique | `ContexteService` avec `ContexteRepository` |
| RC3 nom et type obligatoires | `Contexte.creer(...)` |
