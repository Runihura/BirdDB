# BirdDB – Setup and API Documentation

## Requirements

- Docker
- Docker Compose
- Python 3
- Git

## Environment Setup

Create your own `.env` file from the example template:

```bash
cp .env.example .env
```

Edit `.env` and enter your database credentials.

**Do not commit `.env` to Git.**

## Compile and Start Services

Build and start the database and backend:

```bash
sudo docker compose --env-file .env -f database/compose.yaml up --build -d
```

### Start Only the Backend

If the database is already running:

```bash
sudo docker compose --env-file .env -f database/compose.yaml up -d --build backend
```

## Check Services

Check the status of the running containers:

```bash
sudo docker compose --env-file .env -f database/compose.yaml ps
```

## Check Database Health

Test whether the backend can successfully communicate with MySQL:

```bash
curl http://localhost:8080/api/health/db
```

Expected successful response:

```json
{
    "status": "connected"
}
```

## View Backend Logs

Display the last 50 lines of backend logs:

```bash
sudo docker compose --env-file .env -f database/compose.yaml logs --tail=50 backend
```

## Stop Applications

Stop and remove the running containers:

```bash
sudo docker compose --env-file .env -f database/compose.yaml down
```

This does not remove the database's persistent Docker volume.

---

## Database Import Instructions

The following steps import the AviList CSV dataset into MySQL.

### 1. Create a Python Virtual Environment

```bash
python -m venv .venv
source .venv/bin/activate
```

### 2. Install Dependencies

```bash
python -m pip install -r database/requirements.txt
```

### 3. Import the Dataset

```bash
python database/scripts/import.py database/avilistData/avilist-extended-33698-taxa.csv
```

The import script reads the AviList CSV and populates the database tables.

---

## API Documentation

Base URL:

```text
http://localhost:8080
```

### GET `/api/birds`

Retrieves a list of birds.

**Query parameters:**

| Parameter | Description | Default |
|---|---|---|
| `limit` | Maximum number of birds to return (1–500) | 100 |

**Example:**

```bash
curl "http://localhost:8080/api/birds?limit=10"
```

**Response:** `200 OK` – Returns a JSON array of Bird objects.

**Errors:**
- `400 Bad Request` – Limit is outside the range of 1–500.

### GET `/api/birds/{id}`

Retrieves a bird using its database ID.

**Example:**

```bash
curl http://localhost:8080/api/birds/1
```

**Response:** `