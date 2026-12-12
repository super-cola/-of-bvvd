// ------------------------------------------------------------------
// PAGE: Counter, at #/counter
// What it does: Choose a customer, start an order, add cups, pay or cancel.
// It calls: GET /api/customers · GET /api/drinks · GET /api/toppings · POST /api/orders · POST /api/orders/{id}/cups · GET /api/orders/{id} · POST /api/orders/{id}/pay · POST /api/orders/{id}/cancel (all the calls are in js/api.js)
// To change it: The biggest page. Change it step by step, and test after each change.
// ------------------------------------------------------------------
import { computed, nextTick, onMounted, reactive, ref, watch } from "vue";
import { api } from "../api.js";
import { SHOP_NAME } from "../config.js";
import { ICE_VALUES, SIZES, customerTypeLabel, describeCup, formatFen, iceLabel, kindLabel, statusLabel, toppingImage, toppingLabel } from "../format.js";
import { t } from "../i18n.js";
import { linkTo, route } from "../router.js";
import { useRequest } from "../use-request.js";
import DrinkImage from "../components/DrinkImage.js";
import ErrorBanner from "../components/ErrorBanner.js";

// The order in progress survives a reload of the page.
const ORDER_KEY = "bubble-co.current-order";

// The browser keeps the id in localStorage. In a private window, localStorage can fail: then we do nothing.
function rememberOrder(orderId) {
  try {
    window.localStorage.setItem(ORDER_KEY, String(orderId));
  } catch {
    // nothing to do
  }
}

function forgetOrder() {
  try {
    window.localStorage.removeItem(ORDER_KEY);
  } catch {
    // nothing to do
  }
}

function rememberedOrderId() {
  try {
    return window.localStorage.getItem(ORDER_KEY);
  } catch {
    return null;
  }
}

export default {
  name: "CounterPage",
  components: { DrinkImage, ErrorBanner },
  setup() {
    const drinks = useRequest(api.drinks, []);
    const toppings = useRequest(api.toppings, []);
    const customers = useRequest(api.customers, []);

    const customerId = ref("");
    const suggestion = useRequest(api.suggestion);
    const order = ref(null);
    const busy = ref(false);
    const orderError = ref(null);
    const cupError = ref(null);
    const choice = reactive({ drink: null, size: "M", ice: "NORMAL", toppings: [] });

    const customizeDialog = ref(null);
    const cartDialog = ref(null);

    const cups = computed(() => order.value?.cups ?? []);
    const cupsTotal = computed(() => cups.value.reduce((sum, cup) => sum + (cup.priceFen ?? 0), 0));
    const isOpen = computed(() => order.value?.status === "NEW");
    const customerName = computed(() =>
      customers.data.value.find((customer) => String(customer.id) === customerId.value)?.name ?? "");

    const suggestedDrink = computed(() =>
      drinks.data.value.find((drink) => drink.id === suggestion.data.value?.drinkId));

    watch(customerId, () => {
      suggestion.data.value = null;
      suggestion.error.value = null;
    });

    function getSuggestion() {
      suggestion.data.value = null;
      return suggestion.load(customerId.value);
    }

    function customizeSuggestion() {
      const availableToppings = new Set(toppings.data.value.map((topping) => topping.code));
      const suggestedToppings = suggestion.data.value.toppings.filter((code) => availableToppings.has(code));
      openCustomize(suggestedDrink.value, suggestedToppings);
    }

    function openCustomize(drink, toppingCodes = []) {
      Object.assign(choice, { drink, size: "M", ice: "NORMAL", toppings: toppingCodes });
      cupError.value = null;
      customizeDialog.value.showModal();
    }

    // Runs one action on the order (add a cup, pay, cancel).
    // While it runs, busy is true: the buttons are disabled. If the API says no, the error goes in errorRef.
    // Returns true if it worked.
    async function runOrderAction(action, errorRef) {
      busy.value = true;
      errorRef.value = null;
      try {
        await action();
        return true;
      } catch (error) {
        errorRef.value = error;
        return false;
      } finally {
        busy.value = false;
      }
    }

    async function addCup() {
      if (!order.value && customerId.value === "") {
        cupError.value = new Error(t("counter.chooseCustomerError"));
        return;
      }
      const added = await runOrderAction(async () => {
        if (!order.value) {
          order.value = await api.createOrder(Number(customerId.value));
          rememberOrder(order.value.id);
        }
        await api.addCup(order.value.id, {
          drinkId: choice.drink.id, size: choice.size, ice: choice.ice, toppings: [...choice.toppings],
        });
        order.value = await api.order(order.value.id);
      }, cupError);
      if (added) {
        customizeDialog.value.close();
      }
    }

    const pay = () => runOrderAction(async () => {
      await api.payOrder(order.value.id);
      order.value = await api.order(order.value.id);
      forgetOrder();
    }, orderError);

    const cancel = () => runOrderAction(async () => {
      await api.cancelOrder(order.value.id);
      order.value = await api.order(order.value.id);
      forgetOrder();
    }, orderError);

    function startNewOrder() {
      order.value = null;
      orderError.value = null;
      forgetOrder();
      cartDialog.value.close();
    }

    async function restoreOrder() {
      const orderId = rememberedOrderId();
      if (orderId === null) {
        return;
      }
      try {
        const saved = await api.order(orderId);
        if (saved.status === "NEW") {
          order.value = saved;
          customerId.value = String(saved.customerId);
          return;
        }
      } catch { /* the order is gone: start again */ }
      forgetOrder();
    }

    async function openDrinkFromLink() {
      const drink = drinks.data.value.find((item) => item.id === route.query.drink);
      if (drink) {
        await nextTick();
        openCustomize(drink);
      }
    }

    onMounted(async () => {
      await Promise.all([drinks.load(), toppings.load(), customers.load(), restoreOrder()]);
      await openDrinkFromLink();
    });

    return {
      SHOP_NAME, drinks, toppings, customers, customerId, customerName, order, cups, cupsTotal, isOpen, busy,
      suggestion, suggestedDrink, getSuggestion, customizeSuggestion,
      orderError, cupError, choice, customizeDialog, cartDialog,
      openCustomize, addCup, pay, cancel, startNewOrder,
      ICE_VALUES, SIZES, customerTypeLabel, describeCup, formatFen, iceLabel, kindLabel, statusLabel, toppingImage, toppingLabel, linkTo, t,
    };
  },
  template: `
    <section class="page counter-page" aria-labelledby="counter-title">
      <div class="page-intro">
        <div>
          <h1 id="counter-title">{{ t('counter.title') }}</h1>
          <p>{{ t('counter.subtitle') }}</p>
        </div>
      </div>

      <div class="customer-bar">
        <label for="counter-customer">{{ t('counter.customer') }}</label>
        <select id="counter-customer" v-model="customerId" :disabled="order !== null || suggestion.loading.value">
          <option value="" disabled>{{ t('counter.chooseCustomer') }}</option>
          <option v-for="customer in customers.data.value" :key="customer.id" :value="String(customer.id)">
            {{ customer.name }} · {{ customerTypeLabel(customer.type) }}
          </option>
        </select>
        <a class="text-link" :href="linkTo('/customers')">{{ t('counter.newCustomer') }}</a>
        <button type="button" class="button-light" :disabled="!customerId || suggestion.loading.value" @click="getSuggestion">
          {{ t(suggestion.loading.value ? 'suggestion.loading' : 'suggestion.ask') }}
        </button>
        <span v-if="order" class="customer-bar-order">{{ t('counter.orderWord') }} {{ order.id }} · <span class="status-pill" :data-status="order.status">{{ statusLabel(order.status) }}</span></span>
      </div>

      <ErrorBanner v-if="customers.error.value" :error="customers.error.value" retry @retry="customers.load" />
      <ErrorBanner v-if="drinks.error.value" :error="drinks.error.value" retry @retry="drinks.load" />
      <ErrorBanner v-if="suggestion.error.value" :error="suggestion.error.value" retry @retry="getSuggestion" />

      <div v-if="suggestion.data.value" class="customer-bar" aria-live="polite">
        <strong>{{ suggestion.data.value.drinkName }}</strong>
        <span v-if="suggestion.data.value.toppings.length">
          {{ suggestion.data.value.toppings.map(toppingLabel).join(' · ') }}
        </span>
        <small>{{ t('suggestion.source.' + suggestion.data.value.source) }}</small>
        <button v-if="suggestedDrink" type="button" class="button-dark" @click="customizeSuggestion">
          {{ t('suggestion.customize') }}
        </button>
      </div>

      <div class="counter-grid">
        <button v-for="drink in drinks.data.value" :key="drink.id" class="counter-product" type="button" @click="openCustomize(drink)">
          <span class="counter-product-photo"><DrinkImage :drink-id="drink.id" :name="drink.name" /></span>
          <span class="counter-product-details">
            <span class="counter-product-name">{{ drink.name }}</span>
            <span class="counter-product-price">{{ formatFen(drink.priceMFen) }}</span>
          </span>
        </button>
      </div>
    </section>

    <button class="cart-fab" type="button" :aria-label="t('counter.yourOrder') + ', ' + cups.length" @click="cartDialog.showModal()">
      <span>{{ t('counter.yourOrder') }}</span><strong>{{ cups.length }}</strong>
    </button>

    <dialog ref="customizeDialog" class="dialog customize-dialog" aria-labelledby="customize-title">
      <template v-if="choice.drink">
        <button class="dialog-close" type="button" aria-label="Close" @click="customizeDialog.close()">×</button>
        <div class="customize-layout">
          <div class="customize-photo"><DrinkImage :drink-id="choice.drink.id" :name="choice.drink.name" /></div>
          <div class="customize-details">
            <span class="card-kicker">{{ kindLabel(choice.drink.kind) }}</span>
            <h2 id="customize-title">{{ choice.drink.name }}</h2>

            <fieldset class="choice-row">
              <legend>{{ t('counter.size') }}</legend>
              <label v-for="size in SIZES" :key="size" class="choice-pill">
                <input v-model="choice.size" type="radio" name="size" :value="size">
                <span>{{ size }} <small>{{ formatFen(size === "M" ? choice.drink.priceMFen : choice.drink.priceLFen) }}</small></span>
              </label>
            </fieldset>

            <fieldset class="choice-row">
              <legend>{{ t('counter.ice') }}</legend>
              <label v-for="ice in ICE_VALUES" :key="ice" class="choice-pill">
                <input v-model="choice.ice" type="radio" name="ice" :value="ice">
                <span>{{ iceLabel(ice) }}</span>
              </label>
            </fieldset>

            <fieldset class="topping-fieldset">
              <legend>{{ t('counter.toppings') }}</legend>
              <ErrorBanner v-if="toppings.error.value" :error="toppings.error.value" retry @retry="toppings.load" />
              <div class="topping-grid">
                <label v-for="topping in toppings.data.value" :key="topping.code" class="topping-choice">
                  <input v-model="choice.toppings" type="checkbox" :value="topping.code">
                  <img :src="toppingImage(topping.code)" alt="">
                  <strong>{{ toppingLabel(topping.code) }}</strong>
                  <small>+ {{ formatFen(topping.priceFen) }}</small>
                </label>
              </div>
            </fieldset>

            <p class="form-note">{{ t('counter.ruleHint') }}</p>
            <ErrorBanner v-if="cupError" :error="cupError" />
            <button class="button-dark button-wide" type="button" :disabled="busy" @click="addCup">
              {{ t('counter.addToOrder') }}
            </button>
          </div>
        </div>
      </template>
    </dialog>

    <dialog ref="cartDialog" class="dialog cart-dialog" aria-labelledby="cart-title">
      <div class="cart-header">
        <div>
          <span class="card-kicker">{{ order ? t('counter.orderWord') + " " + order.id : SHOP_NAME }}</span>
          <h2 id="cart-title">{{ t('counter.yourOrder') }}</h2>
          <p v-if="customerName" class="cart-customer">{{ t('counter.for') }} {{ customerName }}</p>
        </div>
        <button class="dialog-close" type="button" aria-label="Close" @click="cartDialog.close()">×</button>
      </div>

      <p v-if="cups.length === 0" class="empty-state">{{ t('counter.emptyCart') }}</p>
      <ul class="cart-items">
        <li v-for="cup in cups" :key="cup.id" class="cart-item">
          <span class="cart-item-photo"><DrinkImage :drink-id="cup.drinkId" :name="cup.drinkName" /></span>
          <span class="cart-item-body">
            <strong>{{ cup.drinkName }}</strong>
            <small>{{ describeCup(cup) }}</small>
            <span class="cart-item-price">{{ formatFen(cup.priceFen) }}</span>
          </span>
        </li>
      </ul>

      <dl v-if="order && order.status === 'PAID'" class="receipt-totals">
        <div><dt>{{ t('receipt.subtotal') }}</dt><dd>{{ formatFen(order.subtotalFen) }}</dd></div>
        <div><dt>{{ t('counter.discount') }} · {{ order.promotion }}</dt><dd>− {{ formatFen(order.discountFen) }}</dd></div>
        <div class="receipt-total"><dt>{{ t('counter.totalPaid') }}</dt><dd>{{ formatFen(order.totalFen) }}</dd></div>
      </dl>
      <div v-else class="cart-subtotal"><span>{{ t('counter.subtotal') }}</span><strong>{{ formatFen(cupsTotal) }}</strong></div>

      <ErrorBanner v-if="orderError" :error="orderError" />

      <div v-if="isOpen" class="form-actions">
        <button class="button-dark button-wide" type="button" :disabled="busy" @click="pay">{{ t('common.pay') }}</button>
        <button class="button-light" type="button" :disabled="busy" @click="cancel">{{ t('common.cancelOrder') }}</button>
      </div>
      <div v-else-if="order" class="success-note" role="status">
        <strong>{{ t('counter.orderWord') }} {{ order.id }} · {{ statusLabel(order.status) }}</strong>
        <div class="form-actions">
          <a class="text-link" :href="linkTo('/orders', { id: order.id })">{{ t('counter.seeReceipt') }}</a>
          <button class="button-dark" type="button" @click="startNewOrder">{{ t('counter.startNew') }}</button>
        </div>
      </div>
    </dialog>
  `,
};
