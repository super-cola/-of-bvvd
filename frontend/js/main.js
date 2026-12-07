import { computed, createApp } from "vue";
import { route, linkTo } from "./router.js";
import { FOOTER_TEXT, SHOP_NAME } from "./config.js";
import SiteHeader from "./components/SiteHeader.js";
import HomePage from "./pages/HomePage.js";
import MenuPage from "./pages/MenuPage.js";
import CounterPage from "./pages/CounterPage.js";
import OrdersPage from "./pages/OrdersPage.js";
import CustomersPage from "./pages/CustomersPage.js";
import ReportPage from "./pages/ReportPage.js";
import StatusPage from "./pages/StatusPage.js";

// The address of each page, after the # in the URL: #/menu shows MenuPage.
// A new page: create its file in js/pages/, import it above, add one line here and one in MENU_LINKS (js/config.js).
const PAGES = {
  "/": HomePage,
  "/menu": MenuPage,
  "/counter": CounterPage,
  "/orders": OrdersPage,
  "/customers": CustomersPage,
  "/report": ReportPage,
  "/status": StatusPage,
};

const NotFoundPage = {
  setup: () => ({ linkTo }),
  template: `<section class="page"><div class="empty-state"><strong>This page does not exist.</strong>
    <p><a :href="linkTo('/')">Back to the home page</a></p></div></section>`,
};

createApp({
  components: { SiteHeader },
  setup() {
    const page = computed(() => PAGES[route.path] ?? NotFoundPage);
    document.title = SHOP_NAME;
    return { page, route, FOOTER_TEXT };
  },
  template: `
    <div class="site-frame">
      <SiteHeader />
      <main class="main-content">
        <component :is="page" :key="route.path" />
      </main>
      <footer class="page-footer">{{ FOOTER_TEXT }}</footer>
    </div>
  `,
}).mount("#app");
