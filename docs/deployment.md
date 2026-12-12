# Bubble Tea Shop — Deployment & Operations Guide

This guide covers running the PostgreSQL database, Spring Boot API container (`bubbletea-api`), Metabase (`v0.65.8.2`), and static frontend locally with Docker / Colima.

## 1. Prerequisites

- Java 21 (for Maven build and `jwebserver`)
- Docker CLI + `docker compose` (with Colima or Docker Desktop)
- Course-supplied files placed in the repository root (ignored by `.gitignore`, never committed):
  - `docker-compose.yml` (`db` on port `5432`, `metabase` on port `3000`)
  - `init.sql` (creates the 5 tables and seeds 5 drinks + 4 toppings)

## 2. Port `5432` Troubleshooting (macOS Homebrew PostgreSQL)

If a local Homebrew PostgreSQL service is running, `bubbletea-db` will fail to bind port `5432`. Stop the local service before starting Docker Compose:

```bash
brew services stop postgresql@16
lsof -i :5432   # should return empty before docker compose up
```

## 3. Image Preparation (DaoCloud Mirror)

When Docker Hub pulls time out, pull the base images via `docker.m.daocloud.io` and tag them with the names expected by `docker-compose.yml` and `Dockerfile`:

```bash
docker pull docker.m.daocloud.io/library/postgres:16
docker tag docker.m.daocloud.io/library/postgres:16 postgres:16

docker pull docker.m.daocloud.io/metabase/metabase:latest
docker tag docker.m.daocloud.io/metabase/metabase:latest metabase/metabase:latest

docker pull docker.m.daocloud.io/library/eclipse-temurin:21-jre
docker tag docker.m.daocloud.io/library/eclipse-temurin:21-jre eclipse-temurin:21-jre

docker pull docker.m.daocloud.io/library/nginx:alpine
docker tag docker.m.daocloud.io/library/nginx:alpine nginx:alpine
```

## 4. Start, Rebuild, and Stop

### Build and start the full stack (`db`, `metabase`, `api`, `nginx`)

```bash
mvn -DskipTests package
docker compose -f docker-compose.yml -f docker-compose.api.yml up -d --build
```

Check container status and endpoints:

```bash
docker compose -f docker-compose.yml -f docker-compose.api.yml ps
curl -s http://localhost:8088/api/drinks
curl -fsS -u owner http://localhost:8088/api/report  # Prompts for BUBBLETEA_OWNER_PASSWORD
```

- **Shop (single-port Nginx entry)**: `http://localhost:8088` (proxies `/api/`, `/swagger-ui/`, and `/v3/api-docs` to `api:8080`)
- **Swagger UI**: `http://localhost:8088/swagger-ui.html` (or `http://localhost:8080/swagger-ui.html`)
- **Metabase**: `http://localhost:3000`

### Optional: serve the frontend standalone (`jwebserver`)

If you prefer running the static frontend outside Nginx on port `5500`:

```bash
cd frontend
jwebserver -p 5500
```

Open `http://localhost:5500` (calls `http://localhost:8080/api`).

### Safe stop and start (preserving data)

```bash
docker compose -f docker-compose.yml -f docker-compose.api.yml stop
docker compose -f docker-compose.yml -f docker-compose.api.yml start
```

> **WARNING — Do NOT run `docker compose down`!**
> `docker-compose.yml` does not mount named volumes for Postgres order data or Metabase's internal H2 metadata. Running `docker compose down` removes the containers and permanently wipes all seeded customers, orders, cups, and your Metabase dashboard/questions. Always use `stop` and `start` instead.

### After rebooting macOS (Colima restart)

```bash
colima start
docker compose -f docker-compose.yml -f docker-compose.api.yml up -d
```

Wait about 30–60 seconds for Metabase to finish booting on `http://localhost:3000`.

## 5. Metabase Setup & Dashboard Queries

Verified on Metabase **`v0.65.8.2`** (`metabase/metabase:latest`, commit `1b3dfb1`).

1. Open `http://localhost:3000` and complete initial admin setup (or sign in).
2. Add a PostgreSQL database connection named **`Bubble Tea`**:
   - **Host**: `db` (container service name on the Compose network, not `localhost`)
   - **Port**: `5432`
   - **Database name**: `bubbletea`
   - **Username**: `bubble`
   - **Password**: `bubble`
3. Create three native SQL questions and add them to a dashboard named **`Bubble Tea`**:

### Question 1 — Revenue per day (`PAID` orders only)

```sql
SELECT created_at::date AS "Day",
       SUM(total_fen) / 100.0 AS "Revenue (CNY)"
FROM customer_order
WHERE status = 'PAID'
GROUP BY 1
ORDER BY 1;
```

Visualization: **Line** chart (`X = Day`, `Y = Revenue (CNY)`).

### Question 2 — Five best-selling drinks (`PAID` orders only)

```sql
SELECT d.name AS "Drink",
       COUNT(*) AS "Cups sold"
FROM cup c
JOIN drink d ON d.id = c.drink_id
JOIN customer_order o ON o.id = c.order_id
WHERE o.status = 'PAID'
GROUP BY 1
ORDER BY 2 DESC, 1
LIMIT 5;
```

Visualization: **Bar** chart (`X = Drink`, `Y = Cups sold`).

### Question 3 — Orders per status (all statuses)

```sql
SELECT status AS "Status",
       COUNT(*) AS "Orders"
FROM customer_order
GROUP BY 1
ORDER BY 1;
```

Visualization: **Donut / Pie** chart (`Dimension = Status`, `Measure = Orders`).

## 6. Demo Dataset Rebuild

If you ever start from a fresh `bubbletea-db` container, populate demo customers and orders via the API and spread `PAID` order timestamps across multiple days:

1. Replay `demo/demo-requests.http` top-to-bottom (creates 3 customers and 8 orders across `PAID`, `CANCELLED`, and `NEW`, covering all 5 drinks `D01`–`D05`).
2. Run the date-shift script so `Revenue per day` spans 4 calendar days:

```bash
docker exec -i bubbletea-db psql -U bubble -d bubbletea < demo/shift-dates.sql
```

3. Refresh the `Bubble Tea` dashboard in Metabase (`http://localhost:3000`).

---

## 7. Quick-Start Snippet for `README.md`

Below is the condensed startup snippet ready to include in the root `README.md`:

```bash
# 1. Stop local Homebrew Postgres if it occupies port 5432
brew services stop postgresql@16

# 2. Build the Spring Boot jar and start db + metabase + api + nginx containers
mvn -DskipTests package
docker compose -f docker-compose.yml -f docker-compose.api.yml up -d --build
```

- Shop (Nginx single address): `http://localhost:8088` (proxies `/api` to `api:8080`)
- Swagger UI: `http://localhost:8088/swagger-ui.html` (or `http://localhost:8080/swagger-ui.html`)
- API directly: `http://localhost:8080/api`
- Metabase (`v0.65.8.2`): `http://localhost:3000` (DB host `db`, port `5432`, database `bubbletea`, user/pass `bubble`)
- Use `docker compose -f docker-compose.yml -f docker-compose.api.yml stop` instead of `down` to keep database and Metabase data.
