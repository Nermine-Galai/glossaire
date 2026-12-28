# 5. Context Map

*Patterns de Context Mapping (slides 16, 17 et 18). Notre module est un Bounded Context de l'application de la classe ; voici ses relations avec ceux des autres groupes.*

```mermaid
flowchart TB
    BC["Groupe Bounded Context<br/>les contextes d'un projet"]:::autre
    G["GLOSSAIRE<br/>notre module : Ubiquitous Language"]:::nous
    EN[Groupe Entity]:::autre
    EV[Groupe Event]:::autre
    CM[Groupe Context Map]:::autre

    BC -- "Customer / Supplier<br/>(U) fournisseur → (D) client<br/>ACL chez nous : ContexteGateway" --> G
    G -- "Open-host Service<br/>+ Published Language" --> EN
    G -- "Open-host Service<br/>+ Published Language" --> EV
    G -- "Open-host Service<br/>+ Published Language" --> CM

    classDef nous fill:#166a70,stroke:#0e4a4e,color:#ffffff
    classDef autre fill:#edf2f6,stroke:#8aa0b3,color:#17283b
```

`U` = upstream (amont), `D` = downstream (aval).

## Les relations, une par une

| Avec | Pattern | Sens | Ce que cela veut dire |
|---|---|---|---|
| **Bounded Context** | Customer / Supplier | Ils sont le fournisseur (amont), nous le client (aval) | Nos termes sont rangés par contexte. Les contextes viennent de leur module : nous leur disons ce dont nous avons besoin (un identifiant, un nom). |
| **Bounded Context** | Anticorruption Layer | De notre côté | `ContexteGateway` traduit leurs données en notre `ContexteId`. Si leur modèle change, seul l'adaptateur change, pas notre modèle. |
| **Entity** | Open-host Service + Published Language | Nous sommes en amont | Leurs entités peuvent porter le nom d'un terme validé de notre glossaire. Ils lisent notre API REST. |
| **Event** | Open-host Service + Published Language | Nous sommes en amont | Leurs événements peuvent utiliser nos termes ; nos propres événements (`TermePropose`, `TermeValide`, `TermeRenduObsolete`) sont publiés dans un format documenté. |
| **Context Map** | Open-host Service + Published Language | Nous sommes en amont | Leur carte peut afficher, pour chaque contexte, le vocabulaire que nous y avons défini. |

## Les patterns chez nous

- **Open-host Service** : notre API REST (`/api/termes`, `/api/contextes`, `/api/evenements`). Un seul protocole ouvert pour tous les groupes, au lieu d'une intégration différente pour chacun.
- **Published Language** : le JSON du contrat (Terme, Contexte, Evenement, Erreur) et les trois événements du domaine. C'est le format commun que les autres groupes peuvent lire.
- **Anticorruption Layer** : `ContexteGateway` (interface dans le domaine du module `terme`) et son adaptateur `ContexteGatewayJdbc`.

## Aujourd'hui et plus tard

Aujourd'hui, les modules des groupes ne sont pas encore branchés ensemble. Pour avancer sans attendre, nous gérons nous-mêmes une petite liste de contextes (module `contexte`), et `ContexteGateway` lit notre table locale. Quand le module du groupe Bounded Context sera disponible, il suffira d'écrire un nouvel adaptateur de `ContexteGateway` qui lit leur API : le modèle `Terme` ne changera pas.

On évite ainsi le **Big Ball of Mud** (slides 13 et 14) : notre modèle reste séparé de celui des autres groupes, et chaque lien entre modules est explicite.
