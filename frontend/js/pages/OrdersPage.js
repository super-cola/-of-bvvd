// ------------------------------------------------------------------
// PAGE: Orders, at #/orders
// What it does: Find one order by its id, or list the orders by status.
// It calls: GET /api/orders/{id} · GET /api/orders?status=PAID · GET /api/customers/{id} · pay and cancel (all the calls are in js/api.js)
// To change it: The texts are in the template below.
// ------------------------------------------------------------------
import { onMounted, ref, watch } from "vue";
import { api } from "../api.js";
import { ORDER_STATUSES, formatDateTime, formatFen, statusLabel } from "../format.js";
import { t } from "../i18n.js";
import { goTo, linkTo, route } from "../router.js";
import { useRequest } from "../use-request.js";
import ErrorBanner from "../components/ErrorBanner.js";
import OrderReceipt from "../components/OrderReceipt.js";

export default {
  name: "OrdersPage",
  components: { ErrorBanner, OrderReceipt },
  setup() {
    const status = ref("");
    const orders = useRequest(api.orders, []);
    const selected = useRequest(api.order);
    const customerName = ref("");
    const searchedId = ref(route.query.id ?? "");
    const busy = ref(false);
    const actionError = ref(null);

    async function loadCustomerName(customerId) {
      customerName.value = "";
      try {
        customerName.value = (await api.customer(customerId)).name;
      } catch { /* the receipt shows the id instead */ }
    }

    async function showOrder(orderId) {
      actionError.value = null;
      await selected.load(orderId);
      if (selected.data.value) {
        loadCustomerName(selected.data.value.customerId);
      }
    }

    function search() {
      goTo("/orders", { id: String(searchedId.value).trim() });
    }

    async function change(action) {
      busy.value = true;
      actionError.value = null;
      try {
        await action(selected.data.value.id);
        await Promise.all([showOrder(selected.data.value.id), orders.load(status.value)]);
      } catch (error) {
        actionError.value = error;
      } finally {
        busy.value = false;
      }
    }

    watch(status, () => orders.load(status.value));
    watch(() => route.query.id, (orderId) => {
      searchedId.value = orderId ?? "";
      if (orderId) {
        showOrder(orderId);
      } else {
        selected.data.value = null;
      }
    });

    onMounted(() => {
      orders.load(status.value);
      if (route.query.id) {
        showOrder(route.query.id);
      }
    });

    return {
      status, orders, selected, customerName, searchedId, busy, actionError, ORDER_STATUSES,
      search, change, pay: () => change(api.payOrder), cancel: () => change(api.cancelOrder),
      formatDateTime, formatFen, linkTo, statusLabel, t,
    };
  },
  template: `
    <section class="page" aria-labelledby="orders-title">
      <div class="page-intro">
        <div>
          <h1 id="orders-title">{{ t('orders.title') }}</h1>
          <p>{{ t('orders.subtitle') }} <code class="contract-hint">GET /api/orders · GET /api/orders/{id}</code></p>
        </div>
        <a class="button-dark" :href="linkTo('/counter')">{{ t('header.newOrder') }}</a>
      </div>

      <form class="search-card" @submit.prevent="search">
        <div class="search-card-copy">
          <span class="search-card-icon" aria-hidden="true">#</span>
          <div><h2>{{ t('orders.lookupTitle') }}</h2><p>{{ t('orders.lookupHint') }}</p></div>
        </div>
        <div class="search-card-controls">
          <label for="order-id" class="sr-only">Order id</label>
          <input id="order-id" v-model="searchedId" type="text" inputmode="numeric" autocomplete="off" placeholder="e.g. 3">
          <button type="submit">{{ t('orders.lookupBtn') }}</button>
        </div>
      </form>

      <ErrorBanner v-if="selected.error.value" :error="selected.error.value" />
      <ErrorBanner v-if="actionError" :error="actionError" />
      <OrderReceipt v-if="selected.data.value && !selected.error.value" :order="selected.data.value"
                    :customer-name="customerName" :busy="busy" @pay="pay" @cancel="cancel" />

      <div class="card orders-list">
        <div class="orders-list-heading">
          <h2>{{ t('orders.allTitle') }}</h2>
          <div class="filters" role="group" aria-label="Filter orders by status">
            <button class="filter" type="button" :aria-pressed="status === ''" @click="status = ''">{{ t('common.all') }}</button>
            <button v-for="value in ORDER_STATUSES" :key="value" class="filter" type="button"
                    :aria-pressed="status === value" @click="status = value">{{ statusLabel(value) }}</button>
          </div>
        </div>
        <ErrorBanner v-if="orders.error.value" :error="orders.error.value" retry @retry="orders.load(status)" />
        <table class="data-table">
          <caption>Orders</caption>
          <thead>
            <tr>
              <th scope="col">{{ t('orders.colOrder') }}</th>
              <th scope="col">{{ t('orders.colCustomer') }}</th>
              <th scope="col">{{ t('orders.colCups') }}</th>
              <th scope="col">{{ t('orders.colStatus') }}</th>
              <th scope="col">{{ t('orders.colCreated') }}</th>
              <th scope="col">{{ t('orders.colTotal') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in orders.data.value" :key="order.id">
              <th scope="row"><a :href="linkTo('/orders', { id: order.id })">{{ t('counter.orderWord') }} {{ order.id }}</a></th>
              <td>#{{ order.customerId }}</td>
              <td>{{ order.cups ? order.cups.length : "—" }}</td>
              <td><span class="status-pill" :data-status="order.status">{{ statusLabel(order.status) }}</span></td>
              <td>{{ formatDateTime(order.createdAt) }}</td>
              <td>{{ order.status === "PAID" ? formatFen(order.totalFen) : "—" }}</td>
            </tr>
          </tbody>
        </table>
        <p v-if="!orders.loading.value && !orders.error.value && orders.data.value.length === 0" class="empty-state">
          {{ status ? t('orders.emptyStatus') : t('orders.emptyAll') }}
        </p>
      </div>
    </section>
  `,
};
