# Teddit Frontend v0.2

Frontend React + TypeScript + Vite per il backend Spring Boot di Teddit.

## Avvio

1. Copia `.env.example` in `.env` (oppure lascia i valori di default).
2. Esegui `npm install` e `npm run dev`.
3. Apri `http://localhost:5173`.

Per aggiornare una precedente versione, sostituisci i file del frontend con questi, senza copiare `node_modules` o `dist`. Se hai modifiche locali, salvale prima.

## Funzionalita

- Home, elenco community, ricerca, dettaglio community con rotta `/communities/:id`.
- Dettaglio post `/posts/:id` e commenti reali tramite API.
- Login/logout Keycloak con Authorization Code + PKCE.
- Tema scuro, layout responsive, loading e gestione errori.
- Upvote/downvote predisposti: il backend attuale riceve `userId` dal client. Non viene inventato un ID. Fino alla mappatura JWT `sub` -> utente Teddit, il voto puo restituire errore.

## Backend necessario

- `GET /communities`, `GET /communities/{id}`, `GET /communities/{id}/members`, `GET /posts/{id}`, `GET /posts/{id}/comments`.
- CORS per `http://localhost:5173`, incluso Authorization e Content-Type.
- Keycloak `teddit`, client `teddit-frontend`, PKCE S256 e redirect `http://localhost:5173/*`.

## Limiti dichiarati

Il backend non espone ancora un feed paginato di post; il frontend non simula post fittizi. La scrittura di commenti e post richiede la rimozione degli ID utente fissi e l'associazione sicura JWT -> utente Teddit. H2 in memoria perde i dati al riavvio salvo ripopolamento `data.sql`.

## Build

`npm run build`
