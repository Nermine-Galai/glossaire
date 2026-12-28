# 2. Domain Vision Statement

*Distillation (slides 19, 20 et 28).*

## À quoi sert le module

Le module **Glossaire** permet à une équipe d'écrire son **langage omniprésent**, contexte par contexte. Experts métier et développeurs y trouvent le sens officiel de chaque mot, avec des exemples. Un mot est d'abord proposé, puis validé quand toute l'équipe est d'accord. Quand un même mot existe dans plusieurs contextes, le module montre ses différents sens côte à côte, pour que personne ne les confonde.

## Distillation : où est la valeur

| Sous-domaine | Ce qu'il contient | Dans le code | Qui |
|---|---|---|---|
| **Core** | Proposer, valider et rendre obsolètes les termes ; détecter les homonymes. C'est la raison d'être du module. | modules `terme` et `evenement` : `Terme`, `DetecteurHomonymes` | A |
| **Supporting** | Gérer les contextes. Nécessaire pour ranger les termes, mais ce n'est pas le cœur. | module `contexte` : `Contexte`, `CodeContexte` | C |
| **Generic** | Stockage en base, identifiants (UUID), serveur web. Aucune règle métier propre à nous. | Spring Boot, JPA, PostgreSQL | outils |

Le module `consultation` (B) ne contient pas de règle métier : ce sont des **Read Models**, des vues en lecture seule sur le Core (homonymes, journal des événements).

## Ce que cela change pour nous

- Les règles R1 à R7 vivent dans le Core, dans l'agrégat `Terme`, et chacune est testée.
- Le Core ne dépend pas du Supporting : un `Terme` connaît son contexte **par identifiant seulement** (`ContexteId`), et lit les contextes à travers `ContexteGateway` (Anticorruption Layer).
- Chaque contexte porte lui-même son type de sous-domaine (`TypeSousDomaine`), donc l'équipe qui utilise notre outil peut faire sa propre distillation.

## Structure à grande échelle : Responsibility Layers (slide 21)

Chaque module du backend a les quatre mêmes couches :

| Couche | Rôle | Exemple (module contexte) |
|---|---|---|
| `api` | Interface utilisateur : reçoit les requêtes HTTP, renvoie le JSON du contrat. | `ContexteController`, `GestionnaireErreursContexte` |
| `application` | Cas d'utilisation : enchaîne les étapes, sans règle métier. | `ContexteService` |
| `domain` | Le modèle et ses règles. Ne dépend de rien (ni Spring, ni JPA). | `Contexte`, `CodeContexte`, `TypeSousDomaine`, `ContexteRepository` |
| `infrastructure` | Technique : base de données. | `ContexteJpa`, `ContexteRepositoryAdapter` |
