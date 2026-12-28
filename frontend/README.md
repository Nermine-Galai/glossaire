# Glossaire · Partie B

La partie B fournit l’interface Next.js et les deux vues de consultation Spring Boot. Le mock conserve les changements dans le stockage local du navigateur.

## Démarrer l’interface

Prérequis : Node.js 20.9 ou plus récent et npm.

```powershell
cd frontend
npm install
Copy-Item .env.example .env.local
npm run dev
```

Ouvrir http://localhost:3000. Si .env.local existe déjà, conserver ses valeurs ou les ajuster. Le mode mock affiche quatre contextes et dix termes. La page Homonymes compare Cargo dans Billing, Customer et Delivery.

## Pages

- / : recherche et filtres des termes.
- /termes/nouveau : proposition.
- /termes/[id] : détail et actions selon le statut.
- /termes/[id]/modifier : modification du contenu.
- /homonymes?nom=Cargo : comparaison par contexte.
- /evenements : journal filtrable par terme.

Le lien /contextes est réservé à la partie C. Sa page sera disponible après intégration.

## Vérifications

```powershell
npm run typecheck
npm test
npm run build
```

## Consultation du backend

Depuis la racine du dépôt commun, avec Java 17+ et Maven :

```powershell
cd backend
mvn test
```

Les tests @JdbcTest utilisent H2 et les scripts de src/test/resources/consultation. Le package consultation ne fait que des SELECT et ne dépend pas du modèle d’écriture.

- GET /api/termes/homonymes?nom=Cargo
- GET /api/evenements
- GET /api/evenements?termeId={uuid}

Après la fusion, démarrer le backend commun avec PostgreSQL, puis mettre NEXT_PUBLIC_USE_MOCK=false dans frontend/.env.local et relancer Next.js. NEXT_PUBLIC_API_URL vaut par défaut http://localhost:8080/api. Les paramètres de connexion PostgreSQL du démarrage autonome sont configurables avec GLOSSAIRE_DB_URL, GLOSSAIRE_DB_USER et GLOSSAIRE_DB_PASSWORD.

Le démarrage autonome du backend de cette livraison expose uniquement les endpoints de consultation. Les endpoints de termes et de contextes seront fournis par les autres membres.
