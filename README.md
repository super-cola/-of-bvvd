# The Bubble Tea Shop App

Team name: () of bvvd

| Member | Student ID | Gitee | Branch | Responsibility |
| --- | --- | --- | --- | --- |
| Sisyphus | 2024903718 | [old-beijing-authentic-neurobi](https://gitee.com/old-beijing-authentic-neurobi) | `menu` | A — project setup, menu and customer APIs |
| Johney | 2024900595 | [UQZX](https://gitee.com/UQZX) | `orders` | B — orders, cups, pricing rules and shared error handling |
| Simon | 2024902585 | [miao-chenghao](https://gitee.com/miao-chenghao) | `platform` | C — payments, cancellations, order lists, Docker, frontend and Metabase |

## Start the shop

Install a JDK supporting Java 21, Maven and Docker Compose. Place the course copies of `docker-compose.yml` and `init.sql` beside `pom.xml`. From the repository root, run:

```shell
mvn package
docker compose -f docker-compose.yml -f docker-compose.api.yml up -d --build
```

Then open:

- **Shop (single-port Nginx entry)**: [http://localhost:8088](http://localhost:8088)
- **Swagger UI (OpenAPI)**: [http://localhost:8088/swagger-ui.html](http://localhost:8088/swagger-ui.html)
- **Direct API**: [http://localhost:8080/api/drinks](http://localhost:8080/api/drinks)
- **Metabase dashboard**: [http://localhost:3000](http://localhost:3000)

Optional standalone frontend without Nginx: `cd frontend && jwebserver -p 5500` → [http://localhost:5500](http://localhost:5500). For port `5432` troubleshooting, demo data seeding (`demo/demo-requests.http` + `demo/shift-dates.sql`) and Metabase SQL queries, see [docs/deployment.md](docs/deployment.md).

## Owner report

Set `BUBBLETEA_OWNER_PASSWORD` in the environment before starting the API or Compose. In the shop, open **Report** and enter that password. In REST Client or Swagger's **Authorize** dialog, use Basic Auth with the username `owner`. Anonymous requests return `401 OWNER_AUTH_REQUIRED`. The report stays locked when no password is configured.

## Drink suggestions

In **Counter**, choose a customer and click **Suggest a drink**. The shop recommends a drink with toppings from paid orders and lets you open it for customization. A customer with no paid history gets a menu recommendation. The payment API still selects the best promotion. DUO applies to orders with at least two cups and discounts half the price of the cheapest cup.

Set `BUBBLETEA_AI_API_KEY` before starting the API or Compose to enable [DeepSeek](https://api-docs.deepseek.com/). `BUBBLETEA_AI_MODEL` defaults to `deepseek-flash`. If the key is absent or the provider is unavailable, recommendations come from the customer's paid history or the menu. The response indicates its source as `AI`, `HISTORY`, or `MENU`. The request to DeepSeek uses drink and topping choices without customer names or IDs.

## Delivery status

| Step | Status in this version |
| --- | --- |
| 1. Menu and customers | Working — browse drinks (cheapest first) and toppings, full customer CRUD, rejects deleting customers with orders (`400 CUSTOMER_HAS_ORDERS`), 12 unit tests. |
| 2. Orders | Working — create orders, add cups with `PriceRules`, ice and topping validation, read by id or status, pay and cancel, 29 service tests (pricing, orders, query and payment). |
| 3. Docker and Metabase | Working — `Dockerfile` + `docker-compose.api.yml` (`api` + `nginx`), demo seed + `demo/shift-dates.sql`, verified `Bubble Tea` Metabase dashboard with 3 SQL charts. |
| Bonus (11 / 11 implemented) | Promotions in `pay`, `GET /api/report`, `GET /api/customers/{id}/orders` + UI history panel, Swagger UI (`springdoc-openapi` 3.0.3), `@WebMvcTest` + `MockMvc` tests (14 controller tests, **65** total), GitHub Actions CI (`.github/workflows/ci.yml`), containerized frontend, Nginx `:8088` single-address proxy, `English / 中文` bilingual toggle, Spring Security owner sign-in for the report, and drink suggestions from paid order history with optional DeepSeek recommendations. |
| Pending before submission | Final team rehearsal and Plan B demo video (`presentation.pdf` delivered at 1.20 MB). |

## API endpoints & verification

| Scope | Endpoints |
| --- | --- |
| Level 1 (8) | `GET /api/drinks` · `GET /api/drinks/{id}` · `GET /api/toppings` · `GET /api/customers` · `GET /api/customers/{id}` · `POST /api/customers` · `PUT /api/customers/{id}` · `DELETE /api/customers/{id}` |
| Level 2 (6) | `POST /api/orders` · `POST /api/orders/{id}/cups` · `GET /api/orders/{id}` · `GET /api/orders?status=...` · `POST /api/orders/{id}/pay` · `POST /api/orders/{id}/cancel` |
| Bonus (3) | `GET /api/report` (owner only) · `GET /api/customers/{id}/orders` · `GET /api/customers/{id}/suggestion` |

Run [requests.http](requests.http) from top to bottom in VS Code REST Client against a local demo database to exercise all 14 Level 1 & Level 2 endpoints plus the Bonus report, customer history, and drink suggestion endpoints. The `#/status` page in the Vue frontend passes `Level 1: 6 / 6`, `Level 2: 3 / 3`, and `Bonus: 1 / 1` (the anonymous report request is expected to return `401`). GitHub Actions CI runs `mvn -B test` on [super-cola/-of-bvvd](https://github.com/super-cola/-of-bvvd/actions).

For orders, reuse `com.bubbletea.service.PriceRules.priceLFen(DrinkKind, int)` for the L size. All prices are integer fen. Deleting a customer first calls `OrderRepository.existsByCustomerId`. Existing orders return HTTP 400 with `CUSTOMER_HAS_ORDERS`. The database foreign key also protects against an order placed during deletion. Menu and customer errors use the shared `BusinessException` and `ApiError` types.

## Team discussion

All 10 questions below are answered together by the team for oral review.

## Do you understand?

1. The frontend sends `drinkId` and `toppings`, but never the price. Why does the server compute the price of a cup?

   Anyone can edit requests in browser DevTools or `curl` and send a fake price such as `1` fen.
   Keeping `PriceRules` and `CupPriceService` on the server ensures every cup uses the real prices from PostgreSQL `drink` and `topping` tables.
   The backend stays the single source of truth for subtotals, promotions, and final order totals.

2. Why do we use `ddl-auto=validate` instead of `create`? What would `create` do to the shop's existing data?

   The course SQL already creates the PostgreSQL tables and loads the initial data.
   With `validate`, Hibernate checks our Java mappings against those tables at startup without changing them.
   With `create`, Hibernate drops and recreates the tables it manages, so existing customers and orders could be lost.

3. Why do we store `PAID` as text instead of a number? How does this affect reporting in Metabase?

   Using `@Enumerated(EnumType.STRING)` stores readable values like `NEW`, `PAID`, and `CANCELLED` instead of fragile ordinal numbers (`0`, `1`, `2`), so reordering enum constants never corrupts old rows.
   In Metabase, our SQL queries can filter directly with `WHERE status = 'PAID'` and show clear `Status` chart labels without extra `CASE` mapping.

4. Why is it a problem to store a cup's toppings as a single string such as `PEARL,PUDDING`? How could we improve the database design?

   A comma-separated string breaks first normal form: PostgreSQL cannot enforce a foreign key to `topping(code)` on each item, and SQL queries cannot easily `JOIN` or count topping sales.
   We also have to parse and split the string in Java (`CupResponse.of`).
   A cleaner design adds a join table `cup_topping (cup_id, topping_code)` with foreign keys to `cup(id)` and `topping(code)` and a composite primary key `(cup_id, topping_code)`.

5. Why do we send DTOs to the frontend instead of returning our database entities?

   DTOs (`OrderResponse`, `CupResponse`, `DrinkResponse`, `CustomerResponse`) separate the public JSON API contract from our internal JPA tables.
   For example, `Cup` stores `toppings` as text in PostgreSQL without a `drinkName` column, whereas `CupResponse` returns a JSON array of strings plus the looked-up `drinkName`.
   DTOs also avoid accidental Hibernate lazy-loading errors and keep the frontend contract stable when entities change.

6. Which classes from Project 1 did we reuse unchanged? Which did we change, and why?

   We reused the core domain concepts and enums (`Size`, `Ice`, `CustomerType`, plus `OrderStatus` and `Promotion`) and the exact pricing/ice/topping limits (`DRINK`, `FRUIT_TEA`, `SMOOTHIE`).
   Instead of Project 1 inheritance (`Drink` / `FruitTea` / `Smoothie`) and console classes (`Shop`, `Console`, `BrewingException`), we mapped `Drink`, `Topping`, `Customer`, `Order`, and `Cup` as JPA `@Entity` classes matching `init.sql`.
   We replaced console error handling with `BusinessException` and `@RestControllerAdvice` (`ApiErrorHandler`), and split `Shop` into Spring services, repositories, and REST controllers.

7. What helped us work in parallel? What was our biggest merge conflict, and how did we resolve it?

   Splitting the repo into three branches (`menu`, `orders`, `platform`) and agreeing early on shared DTOs (`OrderResponse`, `CupResponse`) and error types (`BusinessException`, `ApiError`) let us code in parallel.
   When `OrderQueryService` needed status filtering and `PaymentService` needed `CustomerRepository` while keeping module boundaries intact, we avoided editing teammates' services directly.
   We kept `README.md` and `requests.http` synced through small incremental merges into `master` and ran `mvn -B test` after each merge.

8. What happens if we stop the API, keep the frontend open, and click Menu? What is CORS?

   The frontend stays open, but it cannot fetch fresh menu data while the API is down.
   That is a connection problem, not a CORS restriction.
   CORS lets the API tell the browser which other origins may read its responses.
   Our standalone frontend uses port 5500 and the API uses port 8080, so the browser treats them as different origins.
   With Nginx on port 8088, both share one origin and Nginx returns a gateway error if it cannot reach the API.

9. Did we keep, modify, or rewrite the provided frontend? Why?

   We kept the provided Vue 3 frontend (`js/api.js` and the 7 core pages) untouched at the API-contract level because the grade focuses on the Spring Boot API and `#/status` checks.
   On top of it, we configured `js/config.js` to talk to `/api` behind Nginx on port `8088`, added a `History` order panel on `CustomersPage.js`, and added an `English / 中文` language switcher (`js/i18n.js` and `SiteHeader.js`).

10. The API and the frontend run on different ports. How could a company make both available through one website?

   In production, a company puts a reverse proxy such as Nginx in front of both services on a single public address (port `80` or `443` with HTTPS).
   Our project demonstrates this in `frontend/nginx.conf` and `docker-compose.api.yml`: Nginx serves the Vue static files at `/` and proxies `/api/` (plus `/swagger-ui/` and `/v3/api-docs`) to `http://api:8080`, making browser requests same-origin without CORS issues.

