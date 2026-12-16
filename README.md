# ESERCITAZIONE 2

Applicazione Spring Boot per la gestione di clienti, prodotti e ordini. Espone API REST protette con JWT, usa PostgreSQL per i dati principali e MongoDB per lo storico degli ordini.

## Avvio dell'applicazione

Prerequisiti:
- Docker e Docker Compose
- Java 25, se l'applicazione viene avviata direttamente con Maven

Per avviare tutti i servizi, eseguire nella directory principale:

```bash
docker compose up -d
```

La configurazione avvia:
- Applicazione Spring Boot su `http://localhost:8080`
- PostgreSQL su `localhost:5432`
- MongoDB su `localhost:27017`
- MockServer su `localhost:1080`

Per vedere i log dei container:

```bash
docker compose logs -f
```

Per fermare e rimuovere i servizi:

```bash
docker compose down
```

## Documentazione API

La documentazione Swagger/OpenAPI è disponibile all'indirizzo:

`http://localhost:8080/swagger-ui.html`

Le API sono organizzate nelle aree autenticazione, clienti, prodotti e ordini.

## Autenticazione

Le API registrano gli utenti con il profilo `USER` e supportano il login tramite JWT.

- Registrazione: `POST /api/auth/register`
- Login: `POST /api/auth/login`
- Header protetto: usare `Authorization` con il prefisso `Bearer` seguito dal token JWT

Il secret JWT e il profilo attivo sono configurati tramite le variabili presenti in `config-env/dev.env`.

## Servizi e database

PostgreSQL contiene dati relazionali come clienti, prodotti, ordini e righe d'ordine. Flyway gestisce le migrazioni presenti in `src/main/resources/db/migration`.

MongoDB conserva lo storico delle operazioni degli ordini.

MockServer espone il servizio esterno utilizzato per la verifica dei CAP.
All'avvio, carica automaticamente da `mockserver/expectations.json` la risposta
per la verifica del CAP `20100` (Milano).

## Configurazione

La configurazione principale si trova in:
- `src/main/resources/application.properties`
- `src/main/resources/application-dev.properties`
- `src/main/resources/application-test.properties`
- `config-env/dev.env`
- `config-env/test.env`

Le principali proprieta ambiente sono:
- `SPRING_DATASOURCE_URL`: URL di connessione a PostgreSQL
- `SPRING_DATASOURCE_USERNAME`: username PostgreSQL
- `SPRING_DATASOURCE_PASSWORD`: password PostgreSQL
- `SPRING_DATASOURCE_URL_MONGO`: URL di connessione a MongoDB
- `SPRING_DATASOURCE_DRIVER_CLASS_NAME`: driver JDBC
- `SPRING_PROFILES_ACTIVE`: profilo Spring attivo
- `JWT_SECRET`: segreto utilizzato per la firma dei token JWT

## Test

Eseguire la suite Maven con:

```bash
./mvnw test
```

I test includono test unitari, test del client verso il servizio esterno e test di integrazione con Testcontainers per PostgreSQL e MongoDB.
