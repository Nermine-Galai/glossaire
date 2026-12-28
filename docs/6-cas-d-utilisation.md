# 6. Diagramme de cas d'utilisation

*Ce que l'utilisateur peut faire avec le module Glossaire. Chaque cas d'utilisation correspond à une fonctionnalité (F1 à F9) et à une méthode du code.*

```mermaid
flowchart LR
    A(["👤 Membre de l'équipe<br/>(expert métier ou développeur)"]):::acteur

    subgraph G["Module Glossaire"]
        direction TB
        subgraph T["Termes"]
            UC1(["Proposer un terme"]):::cas
            UC2(["Lister et rechercher les termes"]):::cas
            UC3(["Consulter un terme"]):::cas
            UC4(["Modifier un terme"]):::cas
            UC5(["Valider un terme"]):::cas
            UC6(["Rendre un terme obsolète"]):::cas
            UC7(["Supprimer un terme"]):::cas
        end
        subgraph L["Lecture"]
            UC8(["Comparer les homonymes"]):::cas
            UC9(["Consulter le journal des événements"]):::cas
        end
        subgraph C["Contextes"]
            UC10(["Lister les contextes"]):::cas
            UC11(["Créer un contexte"]):::cas
        end
        I1(["Vérifier que le contexte existe"]):::inclus
        I2(["Vérifier les homonymes"]):::inclus
        I3(["Publier un événement du domaine"]):::inclus
    end

    A --- UC1
    A --- UC2
    A --- UC3
    A --- UC4
    A --- UC5
    A --- UC6
    A --- UC7
    A --- UC8
    A --- UC9
    A --- UC10
    A --- UC11

    UC1 -. "include" .-> I1
    UC1 -. "include" .-> I3
    UC5 -. "include" .-> I3
    UC6 -. "include" .-> I3
    I3 -. "si TermePropose" .-> I2
    UC8 -. "extend" .-> UC3

    classDef acteur fill:#fff7c2,stroke:#a08c1a,color:#1a1a1a
    classDef cas fill:#e1f1ef,stroke:#166a70,color:#17283b
    classDef inclus fill:#edf2f6,stroke:#8aa0b3,color:#17283b
```

## Les cas d'utilisation, un par un

| # | Cas d'utilisation | Ce qui se passe | Règles | Dans le code |
|---|---|---|---|---|
| F1 | Proposer un terme | L'utilisateur donne un nom, une définition, un contexte, des exemples et des synonymes. Le terme est créé avec le statut PROPOSE. | R1, R2, R3, le contexte doit exister | `TermeService.proposerTerme` → `Terme.proposer(...)` |
| F2 | Lister et rechercher les termes | Liste filtrée par contexte, par statut et par nom. | | `TermeService.listerTermes` |
| F3 | Consulter un terme | Page détail : définition, exemples, synonymes, statut. | | `TermeService.trouverTerme` |
| F3 | Modifier un terme | On change la définition, les exemples et les synonymes. Le nom et le contexte ne changent pas. | R2, R6 | `TermeService.modifierTerme` → `Terme.modifier(...)` |
| F4 | Valider un terme | L'équipe est d'accord sur le sens : PROPOSE devient VALIDE. | R4, R5, R6 | `TermeService.validerTerme` → `Terme.valider()` |
| F5 | Rendre un terme obsolète | Le mot n'est plus utilisé. C'est un état final. | R6 | `TermeService.rendreObsolete` → `Terme.rendreObsolete()` |
| F6 | Supprimer un terme | Possible seulement tant que le terme est PROPOSE. | R7 | `TermeService.supprimerTerme` → `Terme.verifierSuppressionPossible()` |
| F7 | Comparer les homonymes | Le même mot dans tous les contextes, côte à côte (exemple « Cargo »). | | `HomonymesController` (Read Model) |
| F8 | Consulter le journal des événements | Tous les événements publiés, du plus récent au plus ancien. | | `EvenementsController` (Read Model) |
| F9 | Lister les contextes | Les contextes en cartes, avec leur type de sous-domaine. | | `ContexteService.lister` |
| F9 | Créer un contexte | Code, nom, description et type (Core, Supporting, Generic). | RC1, RC2, RC3 | `ContexteService.creer` → `Contexte.creer(...)` |

## Les cas inclus

- **Vérifier que le contexte existe** : avant de créer un terme, le module `terme` pose la question à `ContexteGateway` (Anticorruption Layer).
- **Publier un événement du domaine** : chaque changement important (proposer, valider, rendre obsolète) enregistre un événement dans la table `evenement_domaine`.
- **Vérifier les homonymes** : quand un terme est proposé, `PolitiqueHomonymes` cherche le même mot dans les autres contextes (c'est la Policy de l'Event Storming).

## Un seul acteur

Le module n'a qu'un acteur : un membre de l'équipe, qu'il soit expert métier ou développeur. C'est l'idée même du langage omniprésent : tout le monde utilise le même outil et les mêmes mots.
