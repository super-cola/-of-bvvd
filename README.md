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
cd frontend
jwebserver -p 5500
```

Open the [shop](http://localhost:5500). The API serves [drinks](http://localhost:8080/api/drinks) and [Metabase](http://localhost:3000) serves the dashboard. For a first-time Metabase setup, demo data and the three chart queries, follow the [deployment guide](docs/deployment.md).

## Delivery status

| Step | Available in this version |
| --- | --- |
| 1. Menu and customers | Browse drinks and toppings, manage customers and keep customers who have order history. |
| 2. Orders | Create an order, add cups, check prices and topping rules, pay, cancel and filter orders by status. The browser checkout and all 14 API endpoints have been exercised. |
| 3. Docker and Metabase | The Compose configuration, demo data and dashboard setup are included. The three SQL queries have been checked against PostgreSQL. The three charts still need a final visual check on the demonstration machine. |
| Bonus | No bonus feature is claimed. The frontend Report page requires the optional report API. |

## Level 1

| Resource | Endpoints |
| --- | --- |
| Drinks | `GET /api/drinks`, `GET /api/drinks/{id}` |
| Toppings | `GET /api/toppings` |
| Customers | `GET /api/customers`, `POST /api/customers`, `GET /api/customers/{id}`, `PUT /api/customers/{id}`, `DELETE /api/customers/{id}` |

Run [requests.http](requests.http) from top to bottom in VS Code REST Client against a local demo database. It covers all 14 menu, customer and order endpoints. The order examples reuse the returned IDs to pay for a 2200-fen cup, cancel a separate order and filter the results by status. The course Vue frontend can call the API from `http://localhost:5500` or `http://127.0.0.1:5500`.

For orders, reuse `com.bubbletea.service.PriceRules.priceLFen(DrinkKind, int)` for the L size. All prices are integer fen. Deleting a customer first calls `OrderRepository.existsByCustomerId`. Existing orders return HTTP 400 with `CUSTOMER_HAS_ORDERS`. The database foreign key also protects against an order placed during deletion. Menu and customer errors use the shared `BusinessException` and `ApiError` types.

## Team discussion

Before submission, add the team's own 3–5-line answer below each question.

1. Why does the server compute each cup's price when the frontend sends the drink and toppings?
2. Why use `ddl-auto=validate`? What would `create` do to the shop's existing data?
3. Why store `PAID` as text? How does that affect work in Metabase?
4. What are the limitations of storing toppings as comma-separated text? How would you remodel them?
5. Why return DTOs to the frontend instead of JPA entities?
6. Which Project 1 classes did we reuse unchanged, which did we adapt, and why?
7. How did we work in parallel? What was our most difficult merge conflict, and how did we resolve it?
8. When the API stops but the frontend stays open, what happens on the menu page? What is CORS?
9. Which parts of the course frontend did we keep, modify or rewrite, and why?
10. How could a company publish the frontend and API together when they run on different ports?

## A's classroom commits

| Class on 7 December 2026 (China time) | Commit | Change |
| --- | --- | --- |
| S1, 08:30–10:05 | `f634600` | Set up Maven and the Spring Boot application. |
| S2, 14:00–15:35 | `acf92aa` | Map drinks, toppings and customers to the database. |
