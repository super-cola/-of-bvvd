// ------------------------------------------------------------------
// PAGE: Menu, at #/menu
// What it does: All the drinks, with the prices of size M and L.
// It calls: GET /api/drinks (all the calls are in js/api.js)
// To change it: The texts are in the template below.
// ------------------------------------------------------------------
import { computed, onMounted, ref } from "vue";
import { api } from "../api.js";
import { formatFen, kindLabel, plural } from "../format.js";
import { linkTo } from "../router.js";
import { useRequest } from "../use-request.js";
import DrinkImage from "../components/DrinkImage.js";
import ErrorBanner from "../components/ErrorBanner.js";

export default {
  name: "MenuPage",
  components: { DrinkImage, ErrorBanner },
  setup() {
    const drinks = useRequest(api.drinks, []);
    const search = ref("");
    const kind = ref("");
    onMounted(drinks.load);

    const kinds = computed(() => [...new Set(drinks.data.value.map((drink) => drink.kind))]);
    const visibleDrinks = computed(() => drinks.data.value.filter((drink) =>
      (kind.value === "" || drink.kind === kind.value)
      && drink.name.toLowerCase().includes(search.value.trim().toLowerCase())));

    return { drinks, search, kind, kinds, visibleDrinks, formatFen, kindLabel, plural, linkTo };
  },
  template: `
    <section class="page" aria-labelledby="menu-title">
      <div class="page-intro">
        <div>
          <h1 id="menu-title">Find your perfect sip.</h1>
          <p>Something lovely for every mood. <code class="contract-hint">GET /api/drinks</code></p>
        </div>
        <span class="page-count" role="status">{{ drinks.loading.value ? "Loading drinks…" : plural(visibleDrinks.length, "drink") }}</span>
      </div>

      <div class="menu-toolbar">
        <div class="search-field">
          <label for="menu-search">Search drinks</label>
          <input id="menu-search" v-model="search" type="search" placeholder="What are you craving?" autocomplete="off">
        </div>
        <div class="filters" role="group" aria-label="Filter drinks by kind">
          <button class="filter" type="button" :aria-pressed="kind === ''" @click="kind = ''">All</button>
          <button v-for="value in kinds" :key="value" class="filter" type="button"
                  :aria-pressed="kind === value" @click="kind = value">{{ kindLabel(value) }}</button>
        </div>
      </div>

      <ErrorBanner v-if="drinks.error.value" :error="drinks.error.value" retry @retry="drinks.load" />

      <div class="menu-grid">
        <a v-for="drink in visibleDrinks" :key="drink.id" class="menu-card" :href="linkTo('/counter', { drink: drink.id })">
          <span class="menu-card-visual"><DrinkImage :drink-id="drink.id" :name="drink.name" /></span>
          <span class="menu-card-detail">
            <span class="menu-card-kind">{{ kindLabel(drink.kind) }}</span>
            <h2>{{ drink.name }}</h2>
            <span class="menu-card-bottom">
              <span class="menu-card-prices">
                <strong>M {{ formatFen(drink.priceMFen) }}</strong>
                <span v-if="drink.priceLFen !== undefined">L {{ formatFen(drink.priceLFen) }}</span>
              </span>
              <span class="menu-card-action">Order</span>
            </span>
          </span>
        </a>
      </div>

      <div v-if="!drinks.loading.value && !drinks.error.value && visibleDrinks.length === 0" class="empty-state">
        <strong>No drinks found.</strong>
        <p>Try another name or kind.</p>
      </div>
    </section>
  `,
};
