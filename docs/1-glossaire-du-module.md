# 1. Glossaire du module

*Knowledge crunching (slides 3 et 23) : avant de coder, on écrit le vocabulaire de notre propre module. C'est le glossaire du glossaire.*

Ces mots sont les mêmes partout : dans nos discussions, dans le code (classes et méthodes), dans les diagrammes et dans l'interface.

## Les noms

| Mot | Sens dans notre module | Dans le code |
|---|---|---|
| **Terme** | Un mot du vocabulaire officiel d'une équipe, défini dans un seul contexte. | `Terme` (agrégat) |
| **Définition** | La phrase qui donne le sens d'un terme dans son contexte (10 à 500 caractères). | `Definition` (objet valeur) |
| **Exemple** | Une phrase concrète qui montre le terme utilisé dans son contexte. | `exemples` dans `Terme` |
| **Synonyme** | Un autre mot que l'équipe accepte pour désigner le même terme. | `synonymes` dans `Terme` |
| **Contexte** | Le Bounded Context dans lequel un terme a un sens clair et unique (Delivery, Billing…). | `Contexte` (agrégat), `ContexteId` |
| **Type de sous-domaine** | La place d'un contexte dans le métier : Core, Supporting ou Generic. | `TypeSousDomaine` |
| **Statut** | L'état d'un terme dans son cycle de vie : PROPOSE, VALIDE ou OBSOLETE. | `StatutTerme` |
| **Homonyme** | Un terme qui porte le même nom qu'un autre terme, mais dans un autre contexte, avec son propre sens. | `DetecteurHomonymes` |
| **Événement** | Un fait important qui vient de se produire sur un terme : TermePropose, TermeValide ou TermeRenduObsolete. | `EvenementDomaine` et son `type` |

## Les verbes

| Mot | Sens dans notre module | Dans le code |
|---|---|---|
| **Proposer** | Ajouter un nouveau terme au vocabulaire d'un contexte. Il commence en PROPOSE. | `Terme.proposer(...)` |
| **Valider** | L'équipe est d'accord sur le sens du terme : il passe de PROPOSE à VALIDE. Il faut au moins un exemple. | `valider()` |
| **Rendre obsolète** | Déclarer que le mot n'est plus utilisé. C'est un état final. | `rendreObsolete()` |
| **Modifier** | Changer la définition, les exemples ou les synonymes d'un terme non obsolète. | `modifier(...)` |
| **Supprimer** | Retirer un terme, possible seulement tant qu'il est PROPOSE. | `verifierSuppressionPossible()` |
| **Créer un contexte** | Ajouter un contexte avec son code, son nom et son type de sous-domaine. | `Contexte.creer(...)` |

## Exemple du cours

Le mot **Cargo** existe dans trois contextes, avec trois sens :

| Contexte | Sens de « Cargo » |
|---|---|
| Delivery | Expédition à acheminer de l'origine à la destination. |
| Customer Logistics | Objet que le client suit, du dépôt de sa marchandise jusqu'à sa réception. |
| Billing | Objet facturable : ce que l'on facture au client pour un transport. |

Ces trois termes sont des **homonymes**. On garde les trois : chaque contexte a son propre sens (slide 7).
