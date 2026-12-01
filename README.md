# Doodle

Doodle is a small web app for searching Google results and viewing recent search
history. The frontend is built with Vue 3 and Vite. The backend is a Spring Boot
REST API that uses SerpAPI to fetch search results and SQLite to store them.

## How it works

The browser loads the Vue frontend, served by Nginx in the frontend container.
Requests under `/rest` are proxied by Nginx to the Spring Boot backend. The
backend calls SerpAPI, stores searches and results in SQLite, and returns them
to the frontend. The SQLite database is kept in a Docker named volume so it
survives container restarts and rebuilds.

## Requirements

- Docker Desktop with the Linux container engine running
- A valid [SerpAPI API key](https://serpapi.com/manage-api-key)

## Set up and start

From the project root, set your SerpAPI key in the shell you will use to run
Compose.

PowerShell:

```powershell
$env:SERPAPI_API_KEY="<your_api_key>"
```

Linux:

```sh
export SERPAPI_API_KEY="<your_api_key>"
```

Start both services:

```sh
docker compose up --build -d
```

The key is only set in that shell session. If you open a new one, set it again
before running Compose. To see startup output, use
`docker compose logs -f`; press Ctrl+C to stop following logs (the services keep
running).

## Access the app

- Frontend: <http://localhost:5173>
- Backend API: <http://localhost:8080/rest/api>

The frontend sends API requests through its Nginx proxy, so normal app usage
does not require calling the backend directly.

## Run tests

Tests can be run locally without Docker or a SerpAPI key. Local backend tests
require Java 21 and Maven installed and available on `PATH`.

Frontend tests (from the project root; commands are the same in PowerShell and
Linux):

```sh
cd client
npm ci
npm test
```

Backend tests (from the project root; commands are the same in PowerShell and
Linux):

```sh
cd server
mvn test
```

## Useful commands and tips

Run these Compose commands from the project root on either platform:

```sh
# See service status
docker compose ps

# Follow backend logs
docker compose logs -f backend

# Stop containers; database volume is retained
docker compose down

# Stop containers and delete the database volume
docker compose down --volumes
```

- After changing `SERPAPI_API_KEY`, recreate the backend so it receives the
  updated value: `docker compose up -d --force-recreate backend`.
- If search returns HTTP 500, check `docker compose logs --tail 100 backend`.
  An `Invalid API key` message means SerpAPI did not accept the configured key.
- Change host ports by setting `FRONTEND_PORT` or `BACKEND_PORT` in the shell
  before starting Compose. The defaults are `5173` and `8080`.

PowerShell:

```powershell
$env:FRONTEND_PORT="3000"
$env:BACKEND_PORT="8081"
```

Linux:

```sh
export FRONTEND_PORT=3000
export BACKEND_PORT=8081
```
