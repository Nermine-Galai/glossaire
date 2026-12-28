# Fiche de présentation

| | |
|---|---|
| **Matière** | Développement Avancé, 2ᵉ année Génie Logiciel, ISSAT Sousse |
| **Projet** | Outil de conception de logiciels avec l'approche DDD |
| **Intitulé** | Module Ubiquitous Language (Glossaire / Langage omniprésent) |
| **Lien GitHub** | https://github.com/Nermine-Galai/glossaire |

## Membres

| Nom et prénom | Groupe | Partie |
|---|---|---|
| Galai Nermine | ING 02 - G01 | Backend : modules `terme`, `evenement` et `contexte`, base de données, documentation DDD, fusion finale |
| Aloui Tasnim | ING 02 - G01 | Frontend Next.js et Read Models (`consultation`) |

## Description

**Partie réalisée : Bounded Context « Glossaire »** : gestion du langage omniprésent par contexte, avec cycle de vie des termes et détection des homonymes.

Une équipe écrit son vocabulaire officiel, contexte par contexte. Chaque terme a une définition, des exemples et des synonymes. Il est d'abord proposé, puis validé quand l'équipe est d'accord, et peut devenir obsolète. Quand un même mot existe dans plusieurs contextes (par exemple « Cargo » dans Delivery, Customer Logistics et Billing), l'application montre ses différents sens côte à côte.

## Fonctionnalités

| # | Fonctionnalité |
|---|---|
| F1 | Créer un terme (nom, définition, exemples, synonymes, contexte) |
| F2 | Lister et rechercher les termes, par contexte, par statut et par nom |
| F3 | Voir et modifier un terme |
| F4 | Valider un terme (PROPOSE vers VALIDE) |
| F5 | Rendre un terme obsolète |
| F6 | Supprimer un terme encore PROPOSE |
| F7 | Voir les homonymes : le même mot dans tous les contextes |
| F8 | Journal des événements du domaine |
| F9 | Gérer les contextes et leur type de sous-domaine (Core, Supporting, Generic) |

## Concepts DDD appliqués

Ubiquitous Language et Bounded Context, agrégats (`Terme`, `Contexte`), objets valeur, événements du domaine, repositories et factories, service du domaine (`DetecteurHomonymes`), Read Models, Anticorruption Layer (`ContexteGateway`), architecture en couches, distillation (Core, Supporting, Generic), Event Storming et Context Map.

## Technologies

Spring Boot 3 (Java 17), Next.js (TypeScript), PostgreSQL (Docker).

## Documents

1. [Glossaire du module](1-glossaire-du-module.md)
2. [Domain Vision Statement](2-domain-vision-statement.md)
3. [Diagramme de classes](3-diagramme-de-classes.md)
4. [Event Storming](4-event-storming.md)
5. [Context Map](5-context-map.md)
6. [Diagramme de cas d'utilisation](6-cas-d-utilisation.md)
