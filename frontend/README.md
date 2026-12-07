# Bubble & Co · the example frontend of the final project

This is the screen of the bubble tea shop. It calls **your** Spring Boot API on `http://localhost:8080/api`.
It is written in Vue 3, with no build tool: you open the files and change them.

**It is an example.** For the final project, you choose:

1. **Use it as it is.** Your API follows the contract of the subject: the pages work.
2. **Change what you want**: the name, the colors, the texts, hide a page. This README shows how.
3. **Write your own frontend.** Your API still follows the contract.

The frontend is not the main part of your grade: **your API is**. Make the API work first, then change the frontend.

## 1 · Start it

You need: Docker, your API, and Java 21 (for `jwebserver`). No `npm`, no internet: Vue is in `lib/`.

1. Start the database: `docker compose up -d`.
2. Start your API: `mvn spring-boot:run`. Your `CorsConfig` must allow the page:

   ```java
   .allowedOrigins("http://localhost:5500", "http://127.0.0.1:5500")
   ```

3. In this folder (`frontend/`), start a small web server, and keep this terminal open:

   ```bash
   jwebserver -p 5500
   ```

4. Open **http://localhost:5500** in the browser.

A double-click on `index.html` does not work: the browser needs a server.

## 2 · Test your API with the page "API check"

Click **API check** at the top. The page sends the GET requests of the contract to your API and shows the answer:
a green line works, a red line says what is wrong, like `200, but the drinks are not sorted: cheapest first`.
At the top: `Level 1: 6 / 6`, `Level 2: 3 / 3`, `Bonus: 1 / 1`.

Use it often, together with your file `requests.http` (REST Client).

## 3 · The pages

| Page | Address | What it does | It calls | Step |
|---|---|---|---|---|
| Home | `#/` | The banner with the drink of the day, all the drinks | `GET /api/drinks` | 1 |
| Menu | `#/menu` | All the drinks, sizes M and L | `GET /api/drinks` | 1 |
| Customers | `#/customers` | List, add, edit, delete customers | `GET`, `POST /api/customers` · `PUT`, `DELETE /api/customers/{id}` | 1 |
| Counter | `#/counter` | Choose a customer, add cups, pay or cancel | `GET /api/toppings` · `POST /api/orders` · `POST /api/orders/{id}/cups` · `GET /api/orders/{id}` · `POST /api/orders/{id}/pay` · `POST /api/orders/{id}/cancel` | 2 |
| Orders | `#/orders` | Find an order, list the orders by status | `GET /api/orders/{id}` · `GET /api/orders?status=PAID` | 2 |
| Report | `#/report` | Revenue and best sellers | `GET /api/report` | Bonus |
| API check | `#/status` | Tests your GET requests | all the GET requests | 1, 2, bonus |

**The page checks nothing and computes nothing.** The names and the prices of the drinks, the toppings, the cups and the orders all come from your API. The page sends what you choose, even a hot smoothie or an empty name. **Your API** decides:
it computes the prices and applies the rules. When it refuses, the page shows the request, the code and your JSON error:

```
POST /api/orders/1/cups → 400 ICE_NOT_ALLOWED
HOT is not allowed for a SMOOTHIE
```

## 4 · It does not work: what to do

| The page shows | It means | Do this |
|---|---|---|
| `NO_ANSWER` | Your API is stopped, or CORS blocks the page | Send `GET http://localhost:8080/api/drinks` with REST Client. It answers? Then check `CorsConfig`, and press F12, tab Console. |
| `HTTP_404` | Spring did not find the URL | The URL is not in your API yet, or the verb or the path is wrong. |
| `HTTP_500` | A bug in your code | The real message is in the terminal of your API. |
| Another `HTTP_…` | Your error does not follow the contract | Your JSON error must have `status`, `error`, `message`. |
| Nothing changes after your change | The browser keeps the old file | Save the file, then reload with **Ctrl+F5** (Mac: **Cmd+Shift+R**). |

Always keep the browser console open while you work: **F12, tab Console**. A red line there says which file and which line.

## 5 · Change the frontend · simple recipes

Change one thing, save, reload the page, check. Then commit. Small steps.

| I want to change | Open | What to do |
|---|---|---|
| The name of the shop, the footer | `js/config.js` | Change `SHOP_NAME` and `FOOTER_TEXT`. |
| The drink of the day (home page) | `js/config.js` | Change `FEATURED_DRINK_ID`, like `"D01"`. |
| Hide a page (like Report) | `js/config.js` | Put `//` in front of its line in `MENU_LINKS`. |
| The port of my API | `js/config.js` | Change `API_URL`. |
| The colors | `css/theme.css` | Change the values in `:root`, like `--brand: #7a5ad8;`. Each color has a comment: where you see it. |
| The style of one page | `css/<page>.css` | One CSS file per page: `home.css`, `menu.css`, `counter.css`… The pieces of every page (header, buttons, cards) are in `base.css`. |
| A text of a page | `js/pages/…Page.js` | Find the text in the `template`, between the backticks `` ` ``, and change it. |
| The photo of a drink | `images/drinks/` | Replace `D01.png` by your photo, with the same name. |
| The photo of a topping | `images/toppings/` | Replace `PEARL.png`, same name. |
| The name of a kind, an ice, a topping on the screen | `js/format.js` | Change the labels, like `PEARL: "Pearls"`. |

Every page file starts with a short comment: what the page does and which URLs it calls.

To find the CSS of something on the screen: right-click on it, **Inspect**. The panel shows its `class`, like `menu-card`. Search this name in the `css/` folder.

## 6 · Use the AI to change it

You know little about frontend: that is fine. The AI can help, if you ask well, and if you check.

**Ask with the file.** Copy the whole file in your question, say what you want, and what must not change:

```
Here is my file js/pages/MenuPage.js (Vue 3, no build, the template is a string).
I want to show the price of size L in bold.
Do not change the calls to the API. Explain each change in simple English.
```

**Rules**

- One change at a time. Save, reload, check with F12, then commit.
- Never change `js/api.js` and the URLs: the URLs come from the contract. If a page fails, the problem is usually in your API.
- Do not ask the AI to add `npm`, a build tool or a new library: this frontend works with no install.
- Read what the AI gives you. In the questions after your presentation, I can ask about any file you changed.

## 7 · The files

```
index.html            the page: loads the CSS files, Vue and js/main.js
css/theme.css         START HERE for the look: the colors and the font
css/base.css          the pieces of every page: header, footer, buttons, cards, forms, tables
css/home.css …        one CSS file per page: home, menu, customers, counter, orders, report, status
js/config.js          START HERE: your API, the name of the shop, the drink of the day, the menu links
js/api.js             every call to the API, in one place (do not change the URLs)
js/main.js            starts Vue; the list of the pages
js/router.js          the page is in the URL: #/menu, #/orders?id=3
js/use-request.js     one API call: its data, its error, loading
js/format.js          money in fen → ¥14.00, the labels on the screen
js/components/        the header, the error banner, a drink photo, a receipt
js/pages/             one file per page
images/drinks/        the photo of each drink, by its id: D01.png
images/toppings/      the photo of each topping, by its code: PEARL.png
fonts/                the font Fredoka (works with no internet) and its license
lib/                  Vue 3.5.13, the version for the browser
```

Read more: the Vue guide, https://vuejs.org/guide/introduction.html
