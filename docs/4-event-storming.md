# 4. Event Storming

*Slides 29 à 35. Les couleurs sont celles du cours.*

| Couleur | Élément |
|---|---|
| 🟧 orange | Événement du domaine (un fait, au passé) |
| 🟦 bleu | Commande (une intention de l'utilisateur) |
| 🟨 jaune | Agrégat |
| 🟪 lilas | Policy (« quand… alors… ») |
| 🟩 vert | Read Model (l'information pour décider) |
| 🟥 rouge | Hot spot (question ou problème) |

## Étape 1 : Big Picture

On pose d'abord seulement les événements, dans l'ordre du temps.

```mermaid
flowchart LR
    E1[TermePropose]:::evenement --> E2[TermeValide]:::evenement --> E3[TermeRenduObsolete]:::evenement
    H1["Deux contextes ne sont pas d'accord sur le sens d'un mot ?"]:::hotspot -.- E1
    H2["Qui a le droit de valider un terme ?"]:::hotspot -.- E2

    classDef evenement fill:#f7941d,stroke:#b86a0c,color:#1a1a1a
    classDef hotspot fill:#e5484d,stroke:#a52a32,color:#ffffff
```

## Étape 2 : Process Modeling

Pour chaque événement : quelle commande le déclenche, quel agrégat décide, quelle information aide l'utilisateur.

```mermaid
flowchart LR
    U(("Membre de l'équipe")):::acteur

    U --> C1[Proposer un terme]:::commande
    U --> C2[Valider un terme]:::commande
    U --> C3[Rendre obsolète]:::commande

    C1 --> A["TERME<br/>+ invariants R1 à R7"]:::agregat
    C2 --> A
    C3 --> A

    A --> E1[TermePropose]:::evenement
    A --> E2[TermeValide]:::evenement
    A --> E3[TermeRenduObsolete]:::evenement

    E1 --> P["Quand TermePropose,<br/>alors vérifier les homonymes"]:::policy
    P --> S[DetecteurHomonymes]:::agregat
    S --> R1["Liste des homonymes<br/>(affichée avant de valider)"]:::readmodel

    E1 --> R2[Journal des événements]:::readmodel
    E2 --> R2
    E3 --> R2

    H["Deux contextes ne sont pas d'accord<br/>sur le sens d'un mot ?"]:::hotspot -.- R1

    classDef acteur fill:#fff7c2,stroke:#a08c1a,color:#1a1a1a
    classDef commande fill:#4a90d9,stroke:#2b63a1,color:#ffffff
    classDef agregat fill:#f8e16c,stroke:#b39b1c,color:#1a1a1a
    classDef evenement fill:#f7941d,stroke:#b86a0c,color:#1a1a1a
    classDef policy fill:#c8a2c8,stroke:#8a5f8a,color:#1a1a1a
    classDef readmodel fill:#7bc67b,stroke:#3f8a3f,color:#1a1a1a
    classDef hotspot fill:#e5484d,stroke:#a52a32,color:#ffffff
```

**Réponse au hot spot :** on garde les deux sens. Chaque contexte a son propre langage (slide 7) ; le rôle du module est de montrer les homonymes côte à côte, pas d'en supprimer un.

Le second hot spot (« qui a le droit de valider ? ») reste ouvert : dans cette version, tout membre de l'équipe peut valider.

## Étape 3 : Software Design

Le tableau devient du code. Chaque ligne est une commande, avec l'agrégat qui la reçoit, les règles qu'il vérifie et l'événement publié.

| Commande 🟦 | Endpoint | Agrégat 🟨 et méthode | Règles | Événement 🟧 |
|---|---|---|---|---|
| Proposer un terme | `POST /api/termes` | `Terme.proposer(...)` | R1, R2, R3, contexte connu | TermePropose |
| Modifier un terme | `PUT /api/termes/{id}` | `Terme.modifier(...)` | R2, R6 | aucun |
| Valider un terme | `POST /api/termes/{id}/valider` | `Terme.valider()` | R4, R5, R6 | TermeValide |
| Rendre obsolète | `POST /api/termes/{id}/obsolete` | `Terme.rendreObsolete()` | R6 | TermeRenduObsolete |
| Supprimer un terme | `DELETE /api/termes/{id}` | `Terme.verifierSuppressionPossible()` | R7 | aucun |
| Créer un contexte | `POST /api/contextes` | `Contexte.creer(...)` | RC1, RC2, RC3 | aucun |

| Read Model 🟩 | Endpoint | Source |
|---|---|---|
| Liste des homonymes | `GET /api/termes/homonymes?nom=` | tables `terme`, `terme_exemple`, `terme_synonyme` |
| Journal des événements | `GET /api/evenements` | table `evenement_domaine` |
| Liste des contextes | `GET /api/contextes` | table `contexte` |

Dans le code, les trois événements sont une seule classe, `EvenementDomaine`, dont le champ `type` vaut TermePropose, TermeValide ou TermeRenduObsolete. `EvenementPublisherJdbc` les enregistre dans la table `evenement_domaine`.

| Policy 🟪 | Dans le code |
|---|---|
| Quand TermePropose, alors vérifier les homonymes | `PolitiqueHomonymes` écoute les événements, ne réagit qu'au type TermePropose, et appelle `DetecteurHomonymes` |
