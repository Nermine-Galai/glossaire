# Glossaire

Module **Ubiquitous Language** d'une application de conception de logiciels avec l'approche DDD.

Projet de Développement Avancé, ISSAT Sousse, ING 02 G01.
Réalisé par Galai Nermine et Aloui Tasnim.

## Ce que l'utilisateur peut faire

### Avec les termes

| Action | Comment | À savoir |
|---|---|---|
| **Voir tous les termes** | Page d'accueil (« Termes ») | Chaque terme affiche son contexte et son statut. |
| **Rechercher un terme** | Barre de recherche, filtre par contexte, filtre par statut | Les trois filtres se combinent. |
| **Proposer un terme** | Bouton « Proposer un terme » | On donne un nom, une définition, un contexte, des exemples et des synonymes. Le terme commence avec le statut PROPOSE. |
| **Consulter un terme** | Cliquer sur un terme dans la liste | On voit sa définition, ses exemples, ses synonymes et son statut. |
| **Modifier un terme** | Bouton « Modifier » sur la page du terme | On peut changer la définition, les exemples et les synonymes. Le nom et le contexte ne changent pas. |
| **Valider un terme** | Bouton « Valider » | Le terme passe de PROPOSE à VALIDE. Il faut au moins un exemple. |
| **Rendre un terme obsolète** | Bouton « Rendre obsolète » | Le mot n'est plus utilisé. C'est définitif. |
| **Supprimer un terme** | Bouton « Supprimer » | Possible seulement tant que le terme est PROPOSE. |

### Avec les homonymes

| Action | Comment | À savoir |
|---|---|---|
| **Comparer les sens d'un mot** | Page « Homonymes », taper un mot (ex. Cargo) | Le mot s'affiche dans chaque contexte, côte à côte, avec sa définition et ses exemples. |
| **Être prévenu d'un homonyme** | Sur la page d'un terme | Si le mot existe aussi dans d'autres contextes, l'application l'indique. |

### Avec les événements

| Action | Comment | À savoir |
|---|---|---|
| **Voir le journal des événements** | Page « Événements » | Tout ce qui s'est passé, du plus récent au plus ancien : terme proposé, validé, rendu obsolète. |
| **Voir l'historique d'un seul terme** | Liste déroulante « Terme » sur la page « Événements » | |

### Avec les contextes

| Action | Comment | À savoir |
|---|---|---|
| **Voir les contextes** | Page « Contextes » | Chaque contexte affiche son type : Core, Supporting ou Generic. |
| **Créer un contexte** | Bouton « Créer un contexte » | On donne un code, un nom, une description et un type de sous-domaine. |

### Ce que l'application refuse

Les boutons qui ne sont pas permis n'apparaissent pas, ou sont grisés (par exemple « Valider » tant qu'il n'y a pas d'exemple). Si une règle n'est pas respectée, l'application affiche un message clair.

| Situation | Règle |
|---|---|
| Un nom de moins de 2 ou de plus de 50 caractères, ou avec des chiffres | R1 |
| Une définition de moins de 10 ou de plus de 500 caractères | R2 |
| Deux fois le même nom dans le même contexte | R3 |
| Valider un terme qui n'est pas PROPOSE | R4 |
| Valider un terme sans exemple | R5 |
| Modifier ou changer le statut d'un terme OBSOLETE | R6 |
| Supprimer un terme VALIDE ou OBSOLETE | R7 |
| Un code de contexte avec des majuscules, des chiffres ou des espaces | RC1 |
| Deux contextes avec le même code | RC2 |
| Un contexte sans nom ou sans type | RC3 |

### Le cycle de vie d'un terme

```
PROPOSE ──valider──▶ VALIDE ──rendre obsolète──▶ OBSOLETE (définitif)
   └────────────rendre obsolète────────────────────▲
```

## Captures d'écran

**La liste des termes**, avec la recherche et les filtres :

![Liste des termes](captures/termes.png)

**Les homonymes** : le mot « Cargo » dans trois contextes, côte à côte :

![Homonymes de Cargo](captures/homonymes.png)

**La fiche d'un terme**, avec les boutons selon son statut :

![Fiche d'un terme](captures/detail.png)

**Le journal des événements** :

![Journal des événements](captures/evenements.png)

**Les contextes**, avec leur type de sous-domaine :

![Contextes](captures/contextes.png)

## À quoi ça sert

Une équipe écrit ici son vocabulaire officiel, contexte par contexte.

- Un mot est d'abord **proposé**, puis **validé** quand l'équipe est d'accord, et peut devenir **obsolète**.
- Un même mot peut avoir un sens différent selon le contexte. L'application montre ces sens côte à côte : ce sont les **homonymes** (exemple : « Cargo »).

## Ce qu'il faut installer

| Outil | Version |
|---|---|
| Java | 17 ou plus |
| Node.js | 20 ou plus |
| Docker Desktop | lancé |

## Lancer le projet

Ouvrir **trois terminaux** à la racine du dépôt.

### 1. La base de données et Kafka

```bash
docker compose up -d
```

Cette commande lance PostgreSQL (avec les tables et les données du cours), Adminer et Kafka.

### 2. Le backend

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

Le backend répond sur http://localhost:8080/api

### 3. Le frontend

Créer le fichier `frontend/.env.local` avec ces deux lignes :

```
NEXT_PUBLIC_API_URL=http://localhost:8080/api
NEXT_PUBLIC_USE_MOCK=false
```

Puis :

```bash
cd frontend
npm install
npm run dev
```

L'application s'ouvre sur http://localhost:3000

## Les adresses utiles

| Quoi | Adresse |
|---|---|
| Application | http://localhost:3000 |
| API | http://localhost:8080/api/termes |
| Adminer (voir la base) | http://localhost:8081 |
| Kafka | `localhost:9092` |

Pour se connecter à Adminer : système `PostgreSQL`, serveur `db`, utilisateur `glossaire`, mot de passe `glossaire`, base `glossaire_db`.

## Kafka

Chaque événement du domaine (`TermePropose`, `TermeValide`, `TermeRenduObsolete`) est envoyé dans le topic Kafka **`glossaire-evenements`**. Les autres modules de l'application peuvent écouter ce topic pour savoir ce qui se passe dans le glossaire.

Tout est dans une seule classe, `EvenementKafka` :

- le **producteur** envoie un message à chaque événement ;
- le **consommateur** écoute le topic et affiche chaque message reçu dans la console du backend.

Le message est le JSON « Evenement » du contrat :

```json
{ "id": "…", "type": "TermeValide", "termeId": "…", "date": "2027-01-10T10:00:00" }
```

Pour voir les messages du topic :

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic glossaire-evenements --from-beginning
```

Kafka est allumé seulement avec le profil `prod`. Sans Kafka, l'application fonctionne quand même : elle affiche juste un avertissement.

## Lancer sans Docker

Pratique pour essayer rapidement une seule partie.

- **Backend seul** : `./mvnw spring-boot:run`. Il utilise une base H2 en mémoire, sans Kafka.
- **Frontend seul** : mettre `NEXT_PUBLIC_USE_MOCK=true` dans `frontend/.env.local`. Les pages utilisent alors des fausses données.

## Les tests

```bash
cd backend
./mvnw test
```

## Tout arrêter

```bash
docker compose down
```

Pour repartir de zéro (base vidée puis recréée avec les données du cours) :

```bash
docker compose down -v
docker compose up -d
```

## En cas de problème

**Le backend affiche « password authentication failed ».**
Un autre PostgreSQL installé sur la machine utilise déjà le port 5432. Il faut arrêter ce service (Windows : `services.msc`, service `postgresql-x64-…`), puis relancer `docker compose up -d`.

**Le port 8080 ou 3000 est déjà utilisé.**
Une autre copie du backend ou du frontend tourne encore. Il faut la fermer avant de relancer.

## Comment le dépôt est rangé

```
backend/              Spring Boot : modules terme, evenement, consultation, contexte
frontend/             Next.js : pages termes, homonymes, événements, contextes
database/             schema.sql (les tables) et seed.sql (les données du cours)
docs/                 la documentation DDD et la fiche de présentation
docker-compose.yml    PostgreSQL, Adminer et Kafka
```

## La documentation

- [Fiche de présentation](docs/fiche-de-presentation.md)
- [1. Glossaire du module](docs/1-glossaire-du-module.md)
- [2. Domain Vision Statement](docs/2-domain-vision-statement.md)
- [3. Diagramme de classes](docs/3-diagramme-de-classes.md)
- [4. Event Storming](docs/4-event-storming.md)
- [5. Context Map](docs/5-context-map.md)
- [6. Diagramme de cas d'utilisation](docs/6-cas-d-utilisation.md)
