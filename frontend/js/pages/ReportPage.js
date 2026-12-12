// ------------------------------------------------------------------
// PAGE: Report (bonus), at #/report
// What it does: The revenue and the best sellers.
// It calls: GET /api/report · GET /api/orders?status=PAID (all the calls are in js/api.js)
// ------------------------------------------------------------------
import { computed, ref } from "vue";
import { api } from "../api.js";
import { formatFen } from "../format.js";
import { pluralCount, t } from "../i18n.js";
import { useRequest } from "../use-request.js";
import DrinkImage from "../components/DrinkImage.js";
import ErrorBanner from "../components/ErrorBanner.js";

const BEST_SELLER_COUNT = 5;

// Counts the cups of the paid orders, drink by drink.
function countCupsByDrink(orders) {
  const counts = new Map();
  for (const cup of orders.flatMap((order) => order.cups ?? [])) {
    const current = counts.get(cup.drinkId) ?? { drinkId: cup.drinkId, name: cup.drinkName, cups: 0 };
    current.cups += 1;
    counts.set(cup.drinkId, current);
  }
  return [...counts.values()].sort((first, second) => second.cups - first.cups);
}

export default {
  name: "ReportPage",
  components: { DrinkImage, ErrorBanner },
  setup() {
    const report = useRequest(api.report);
    const password = ref("");
    const signedIn = ref(false);
    let ownerPassword = "";
    const paidOrders = useRequest(() => api.orders("PAID"), []);

    const averageFen = computed(() => {
      const value = report.data.value;
      return value && value.paidOrders > 0 ? Math.round(value.revenueFen / value.paidOrders) : null;
    });
    const bestSellers = computed(() => countCupsByDrink(paidOrders.data.value).slice(0, BEST_SELLER_COUNT));
    const maxCups = computed(() => Math.max(1, ...bestSellers.value.map((drink) => drink.cups)));

    async function signIn() {
      const enteredPassword = password.value;
      await report.load(enteredPassword);
      password.value = "";
      if (!report.error.value) {
        ownerPassword = enteredPassword;
        signedIn.value = true;
        await paidOrders.load();
      }
    }

    async function refresh() {
      await report.load(ownerPassword);
      if (report.error.value?.status === 401) {
        signOut();
      } else if (!report.error.value) {
        await paidOrders.load();
      }
    }

    function signOut() {
      ownerPassword = "";
      signedIn.value = false;
      report.data.value = null;
      paidOrders.data.value = [];
      paidOrders.error.value = null;
    }

    return {
      report, paidOrders, password, signedIn, signIn, signOut, refresh,
      averageFen, bestSellers, maxCups, formatFen, pluralCount, t,
    };
  },
  template: `
    <section class="page" aria-labelledby="report-title">
      <div class="page-intro">
        <div>
          <h1 id="report-title">{{ t('report.title') }}</h1>
          <p>{{ t('report.subtitle') }} <code class="contract-hint">GET /api/report</code></p>
        </div>
        <div v-if="signedIn" class="form-actions">
          <button class="button-dark" type="button" :disabled="report.loading.value || paidOrders.loading.value" @click="refresh">
            {{ t('report.refresh') }} <span aria-hidden="true">↻</span>
          </button>
          <button class="button-light" type="button" :disabled="report.loading.value || paidOrders.loading.value" @click="signOut">
            {{ t('report.signOut') }}
          </button>
        </div>
      </div>

      <ErrorBanner v-if="report.error.value" :error="report.error.value" />
      <form v-if="!signedIn" class="card owner-sign-in" @submit.prevent="signIn" aria-labelledby="owner-sign-in-title">
        <h2 id="owner-sign-in-title">{{ t('report.signIn') }}</h2>
        <label for="owner-password">{{ t('report.password') }}</label>
        <input id="owner-password" v-model="password" type="password" autocomplete="current-password" required :disabled="report.loading.value">
        <button class="button-dark" type="submit" :disabled="report.loading.value">{{ t('report.signIn') }}</button>
      </form>

      <template v-else>
      <div class="metrics">
        <div class="metric"><span>{{ t('report.revenue') }}</span><strong>{{ formatFen(report.data.value?.revenueFen) }}</strong></div>
        <div class="metric"><span>{{ t('report.paidOrders') }}</span><strong>{{ report.data.value?.paidOrders ?? "—" }}</strong></div>
        <div class="metric"><span>{{ t('report.avgOrder') }}</span><strong>{{ formatFen(averageFen) }}</strong></div>
      </div>

      <div class="card">
        <div class="card-heading">
          <div><span class="card-mark" aria-hidden="true">01</span><h2>{{ t('report.bestSellers') }}</h2></div>
          <p>{{ t('report.bestSellersDesc') }} · <code class="contract-hint">GET /api/orders?status=PAID</code></p>
        </div>
        <ErrorBanner v-if="paidOrders.error.value" :error="paidOrders.error.value" />
        <ol class="bars">
          <li v-for="(drink, index) in bestSellers" :key="drink.drinkId" class="bar">
            <span class="bar-head">
              <span class="bar-identity">
                <span class="bar-thumbnail"><DrinkImage :drink-id="drink.drinkId" :name="drink.name" /></span>
                <span class="bar-rank">{{ String(index + 1).padStart(2, "0") }}</span>
                <strong>{{ drink.name }}</strong>
              </span>
              <span class="bar-value">{{ pluralCount(drink.cups, "cup") }}</span>
            </span>
            <span class="bar-track"><span class="bar-fill" :style="{ width: (100 * drink.cups / maxCups) + '%' }"></span></span>
          </li>
        </ol>
        <p v-if="!paidOrders.loading.value && !paidOrders.error.value && bestSellers.length === 0" class="empty-state">{{ t('report.empty') }}</p>
      </div>
      </template>
    </section>
  `,
};
