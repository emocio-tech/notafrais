# NotaFrais — front

Interface web de NotaFrais : React 18, Vite, TypeScript et Tailwind CSS. Elle consomme l'API JSON du back Spring Boot ; les pages Thymeleaf du back restent disponibles en parallèle.

## Prérequis

Node.js 20 LTS ou supérieur.

## Lancer en développement

Dans deux terminaux, depuis la racine du dépôt :

```
./mvnw spring-boot:run          # back sur http://localhost:8080
cd front && npm install && npm run dev   # front sur http://localhost:5173
```

Le serveur Vite relaie `/api/*` vers `http://localhost:8080/*` (voir `vite.config.ts`). Le préfixe `/api` évite le conflit entre les routes du front (`/notes/12`) et celles du back qui servent aussi des pages HTML.

## Build

```
npm run build    # vérification TypeScript puis build dans dist/
```

En production, servir `dist/` derrière un reverse proxy qui applique la même règle : `/api/*` vers le back, sans le préfixe, et toute autre route vers `index.html`.

## Structure

- `src/api.ts` : client typé de l'API (notes, employés, rapports, export CSV, santé).
- `src/components/ui.tsx` : composants de base (boutons, cartes, badges de statut, champs, indicateurs).
- `src/pages/` : liste filtrable des notes, détail et changement de statut, création, rapport mensuel.
