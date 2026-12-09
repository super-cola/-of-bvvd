# The Bubble Tea Shop App

Team name: () of bvvd

| Member | Student ID | Gitee | Branch | Responsibility |
| --- | --- | --- | --- | --- |
| Sisyphus | 2024903718 | [old-beijing-authentic-neurobi](https://gitee.com/old-beijing-authentic-neurobi) | `menu` | A — project setup, menu and customer APIs |
| Johney | 2024900595 | [UQZX](https://gitee.com/UQZX) | `orders` | B — orders, cups, pricing rules and shared error handling |
| Simon | 2024902585 | [miao-chenghao](https://gitee.com/miao-chenghao) | `platform` | C — payments, cancellations, order lists, Docker, frontend and Metabase |

## Run locally

Use Maven and a JDK that supports Java 21. Start the course PostgreSQL database with the supplied schema and seed data. By default the API connects to `localhost:5432/bubbletea` with the course demo account. Spring validates the existing tables at startup. For a different database, set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` in your environment.

From the repository root, run:

```shell
mvn test
mvn spring-boot:run
```

The API listens on port 8080. For the Docker setup, demo data and the three Metabase charts, see the [deployment guide](docs/deployment.md).

## Level 1

| Resource | Endpoints |
| --- | --- |
| Drinks | `GET /api/drinks`, `GET /api/drinks/{id}` |
| Toppings | `GET /api/toppings` |
| Customers | `GET /api/customers`, `POST /api/customers`, `GET /api/customers/{id}`, `PUT /api/customers/{id}`, `DELETE /api/customers/{id}` |

Run [requests.http](requests.http) from top to bottom in VS Code REST Client against a local demo database. It covers all 14 menu, customer and order endpoints. The order examples reuse the returned IDs to pay for a 2200-fen cup, cancel a separate order and filter the results by status. The course Vue frontend can call the API from `http://localhost:5500` or `http://127.0.0.1:5500`.

For orders, reuse `com.bubbletea.service.PriceRules.priceLFen(DrinkKind, int)` for the L size. All prices are integer fen. Deleting a customer first calls `OrderRepository.existsByCustomerId`. Existing orders return HTTP 400 with `CUSTOMER_HAS_ORDERS`. The database foreign key also protects against an order placed during deletion. Menu and customer errors use the shared `BusinessException` and `ApiError` types.

## A's classroom commits

| Class on 7 December 2026 (China time) | Commit | Change |
| --- | --- | --- |
| S1, 08:30–10:05 | `f634600` | Set up Maven and the Spring Boot application. |
| S2, 14:00–15:35 | `acf92aa` | Map drinks, toppings and customers to the database. |
