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

Technical notes for the team's review. Questions 6, 7 and 9 still need the team's account of its work.

## Do you understand?

1. The frontend sends `drinkId` and `toppings`, but never the price. Why does the server compute the price of a cup?

2. Why do we use `ddl-auto=validate` instead of `create`? What would `create` do to the shop's existing data?

   The course SQL already creates the PostgreSQL tables and loads the initial data.
   With `validate`, Hibernate checks our Java mappings against those tables at startup without changing them.
   With `create`, Hibernate drops and recreates the tables it manages, so existing customers and orders could be lost.

3. Why do we store `PAID` as text instead of a number? How does this affect reporting in Metabase?

4. Why is it a problem to store a cup's toppings as a single string such as `PEARL,PUDDING`? How could we improve the database design?

5. Why do we send DTOs to the frontend instead of returning our database entities?

6. Which classes from Project 1 did we reuse unchanged? Which did we change, and why?

7. What helped us work in parallel? What was our biggest merge conflict, and how did we resolve it?

8. What happens if we stop the API, keep the frontend open, and click Menu? What is CORS?

   The frontend stays open, but it cannot fetch fresh menu data while the API is down.
   That is a connection problem, not a CORS restriction.
   CORS lets the API tell the browser which other origins may read its responses.
   Our frontend uses port 5500 and our API uses port 8080, so the browser treats them as different origins.

9. Did we keep, modify, or rewrite the provided frontend? Why?

10. The API and the frontend run on different ports. How could a company make both available through one website?

