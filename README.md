# Glossaire : module Ubiquitous Language

Projet DDD, Développement Avancé, ISSAT Sousse (2ᵉ année Génie Logiciel).

Une équipe y écrit son vocabulaire officiel, contexte par contexte : chaque terme est proposé, validé, puis éventuellement rendu obsolète. Un même mot peut avoir un sens différent dans chaque contexte (les homonymes).

## Prérequis

Java 17 ou plus, Node.js 20 ou plus, Docker Desktop.

## Lancer le projet

Trois terminaux, depuis la racine du dépôt.

**1. La base de données** (PostgreSQL avec les tables et les données du cours)

```bash
docker compose up -d
```

**2. Le backend** (http://localhost:8080/api)

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

**3. Le frontend** (http://localhost:3000)

Créer le fichier `frontend/.env.local` (il n'est pas versionné) :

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

## Lancer sans Docker

- **Backend seul** : `./mvnw spring-boot:run` démarre avec une base H2 en mémoire.
- **Frontend seul** : mettre `NEXT_PUBLIC_USE_MOCK=true` dans `frontend/.env.local`. Les pages utilisent alors des fausses données et n'ont pas besoin du backend.

## Voir la base

Adminer : http://localhost:8081

| Champ | Valeur |
|---|---|
| Système | PostgreSQL |
| Serveur | `db` |
| Utilisateur | `glossaire` |
| Mot de passe | `glossaire` |
| Base | `glossaire_db` |

Pour repartir de zéro (tables et données recréées) :

```bash
docker compose down -v
docker compose up -d
```

## Tests

```bash
cd backend
./mvnw test
```

## En cas de problème

**Le backend ne se connecte pas à la base (« password authentication failed »).** Un autre PostgreSQL installé sur la machine utilise déjà le port 5432, et le backend lui parle au lieu de parler à Docker. Arrêter ce service (Windows : `services.msc`, service `postgresql-x64-…`), puis relancer `docker compose up -d`.

## Organisation du dépôt

```
backend/              Spring Boot : modules terme, evenement, consultation, contexte
frontend/             Next.js : pages termes, homonymes, événements, contextes
database/             schema.sql (tables) et seed.sql (données du cours)
docs/                 documentation DDD et fiche de présentation
docker-compose.yml    PostgreSQL et Adminer
```

## Documentation

- [Fiche de présentation](docs/fiche-de-presentation.md)
- [1. Glossaire du module](docs/1-glossaire-du-module.md)
- [2. Domain Vision Statement](docs/2-domain-vision-statement.md)
- [3. Diagramme de classes](docs/3-diagramme-de-classes.md)
- [4. Event Storming](docs/4-event-storming.md)
- [5. Context Map](docs/5-context-map.md)
- [6. Diagramme de cas d'utilisation](docs/6-cas-d-utilisation.md)
