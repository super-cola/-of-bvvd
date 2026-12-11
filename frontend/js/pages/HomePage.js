// ------------------------------------------------------------------
// PAGE: Home, at #/
// What it does: A banner with the drink of the day (name and price from the API), three small cards, then all the drinks.
// It calls: GET /api/drinks (all the calls are in js/api.js)
// To change it: The texts are in the template below. The drink of the day: FEATURED_DRINK_ID in js/config.js.
// ------------------------------------------------------------------
import { computed, onMounted } from "vue";
import { api } from "../api.js";
import { FEATURED_DRINK_ID } from "../config.js";
import { formatFen, kindLabel } from "../format.js";
import { t } from "../i18n.js";
import { linkTo } from "../router.js";
import { useRequest } from "../use-request.js";
import DrinkImage from "../components/DrinkImage.js";
import ErrorBanner from "../components/ErrorBanner.js";

export default {
  name: "HomePage",
  components: { DrinkImage, ErrorBanner },
  setup() {
    const drinks = useRequest(api.drinks, []);
    onMounted(drinks.load);

    // The drink of the day: FEATURED_DRINK_ID, or the first drink if this id is not in the menu.
    const featured = computed(() =>
      drinks.data.value.find((drink) => drink.id === FEATURED_DRINK_ID) ?? drinks.data.value[0]);

    return { drinks, featured, formatFen, kindLabel, linkTo, t };
  },
  template: `
    <div class="home-page">
      <section class="promo-banner" aria-labelledby="home-title">
        <div class="promo-copy">
          <h1 id="home-title">{{ t('home.title') }}</h1>
          <p>{{ t('home.subtitle') }}</p>
          <div class="promo-actions">
            <a class="button-sun" :href="linkTo('/counter')">{{ t('home.orderDrink') }}</a>
            <a class="button-ghost" :href="linkTo('/menu')">{{ t('home.seeMenu') }}</a>
          </div>
        </div>

        <figure v-if="featured" class="promo-visual">
          <span class="promo-photo"><DrinkImage :drink-id="featured.id" :name="featured.name" /></span>
          <span class="price-sticker">
            <span class="pearl-face" aria-hidden="true"><i></i><i></i></span>
            <strong>{{ formatFen(featured.priceMFen) }}</strong>
            <small>{{ t('home.sizeM') }}</small>
          </span>
          <figcaption>{{ t('home.featuredLabel') }} <strong>{{ featured.name }}</strong></figcaption>
        </figure>

        <!-- The little pearls that fall at the bottom of the banner: only decoration. -->
        <span class="promo-pearls" aria-hidden="true"><i v-for="pearl in 9" :key="pearl"></i></span>
      </section>

      <div v-if="drinks.error.value" class="home-error">
        <ErrorBanner :error="drinks.error.value" retry @retry="drinks.load" />
      </div>

      <section class="perks" aria-label="Why our drinks">
        <div class="perk">
          <span class="perk-icon" aria-hidden="true">
            <svg viewBox="0 0 48 48"><circle cx="24" cy="24" r="16"/><circle cx="24" cy="24" r="3"/><path d="M24 8v13m0 6v13M8 24h13m6 0h13M13 13l9 9m4 4 9 9M35 13l-9 9m-4 4-9 9"/></svg>
          </span>
          <span><strong>{{ t('home.perk1Title') }}</strong><small>{{ t('home.perk1Desc') }}</small></span>
        </div>
        <div class="perk">
          <span class="perk-icon" aria-hidden="true">
            <svg viewBox="0 0 48 48"><path d="M17 12h14l-2 26H19z"/><path d="M15 12h18M26 12l3-6"/></svg>
          </span>
          <span><strong>{{ t('home.perk2Title') }}</strong><small>{{ t('home.perk2Desc') }}</small></span>
        </div>
        <a class="perk" :href="linkTo('/counter', featured ? { drink: featured.id } : {})">
          <span class="perk-icon" aria-hidden="true">
            <svg viewBox="0 0 48 48"><path d="M24 10v28M10 24h28"/><circle cx="24" cy="24" r="17"/></svg>
          </span>
          <span><strong>{{ t('home.perk3Title') }}</strong><small>{{ t('home.perk3Desc') }}</small></span>
        </a>
      </section>

      <section class="home-drinks" aria-labelledby="home-drinks-title">
        <div class="home-drinks-head">
          <h2 id="home-drinks-title">{{ t('home.drinksTitle') }}</h2>
          <a class="text-link" :href="linkTo('/menu')">{{ t('home.allMenu') }}</a>
        </div>
        <div class="menu-grid">
          <a v-for="drink in drinks.data.value" :key="drink.id" class="menu-card" :href="linkTo('/counter', { drink: drink.id })">
            <span class="menu-card-visual"><DrinkImage :drink-id="drink.id" :name="drink.name" /></span>
            <span class="menu-card-detail">
              <span class="menu-card-kind">{{ kindLabel(drink.kind) }}</span>
              <h3 class="menu-card-title">{{ drink.name }}</h3>
              <span class="menu-card-bottom">
                <span class="menu-card-prices"><strong>{{ formatFen(drink.priceMFen) }}</strong></span>
                <span class="menu-card-action">{{ t('common.order') }}</span>
              </span>
            </span>
          </a>
        </div>
      </section>
    </div>
  `,
};
