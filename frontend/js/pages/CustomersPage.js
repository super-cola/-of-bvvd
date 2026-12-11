// ------------------------------------------------------------------
// PAGE: Customers, at #/customers
// What it does: List, add, edit and delete customers.
// It calls: GET /api/customers · POST /api/customers · PUT /api/customers/{id} · DELETE /api/customers/{id} (all the calls are in js/api.js)
// To change it: The texts are in the template below.
// ------------------------------------------------------------------
import { onMounted, reactive, ref } from "vue";
import { api } from "../api.js";
import { API_URL } from "../config.js";
import { CUSTOMER_TYPES, describeCup, formatDateTime, formatFen, plural } from "../format.js";
import { useRequest } from "../use-request.js";
import ErrorBanner from "../components/ErrorBanner.js";

const emptyForm = () => ({ id: null, name: "", type: "STUDENT" });

async function fetchCustomerOrders(customerId) {
  const path = `/customers/${customerId}/orders`;
  let response;
  try {
    response = await fetch(`${API_URL}${path}`);
  } catch {
    throw { request: `GET ${path}`, status: 0, code: "NO_ANSWER", message: "The API did not answer." };
  }
  const body = await response.json().catch(() => null);
  if (!response.ok) {
    throw {
      request: `GET ${path}`,
      status: response.status,
      code: body?.error || `HTTP_${response.status}`,
      message: body?.message || response.statusText,
    };
  }
  return body;
}

export default {
  name: "CustomersPage",
  components: { ErrorBanner },
  setup() {
    const customers = useRequest(api.customers, []);
    const form = reactive(emptyForm());
    const saving = ref(false);
    const actionError = ref(null);
    const notice = ref("");
    const historyCustomer = ref(null);
    const historyOrders = ref([]);
    const historyLoading = ref(false);
    const historyError = ref(null);
    onMounted(customers.load);

    async function run(action, successText) {
      saving.value = true;
      actionError.value = null;
      notice.value = "";
      try {
        await action();
        notice.value = successText;
        await customers.load();
        return true;
      } catch (error) {
        actionError.value = error;
        return false;
      } finally {
        saving.value = false;
      }
    }

    async function save() {
      const customer = { name: form.name, type: form.type };
      const saved = form.id === null
        ? await run(() => api.createCustomer(customer), `${form.name} is a new customer.`)
        : await run(() => api.updateCustomer(form.id, customer), `Customer ${form.id} is saved.`);
      if (saved) {
        cancelEdit();
      }
    }

    function edit(customer) {
      Object.assign(form, { id: customer.id, name: customer.name, type: customer.type });
      notice.value = "";
      actionError.value = null;
    }

    async function remove(customer) {
      if (window.confirm(`Delete ${customer.name}?`)) {
        const deleted = await run(() => api.deleteCustomer(customer.id), `${customer.name} is deleted.`);
        if (deleted && historyCustomer.value?.id === customer.id) {
          closeHistory();
        }
      }
    }

    async function viewHistory(customer) {
      historyCustomer.value = customer;
      historyOrders.value = [];
      historyError.value = null;
      historyLoading.value = true;
      try {
        historyOrders.value = await fetchCustomerOrders(customer.id);
      } catch (error) {
        historyError.value = error;
      } finally {
        historyLoading.value = false;
      }
    }

    function closeHistory() {
      historyCustomer.value = null;
      historyOrders.value = [];
      historyError.value = null;
    }

    function cancelEdit() {
      Object.assign(form, emptyForm());
    }

    return {
      customers, form, saving, actionError, notice,
      historyCustomer, historyOrders, historyLoading, historyError,
      CUSTOMER_TYPES, plural, formatFen, formatDateTime, describeCup,
      save, edit, remove, cancelEdit, viewHistory, closeHistory,
    };
  },
  template: `
    <section class="page" aria-labelledby="customers-title">
      <div class="page-intro">
        <div>
          <h1 id="customers-title">Our regulars.</h1>
          <p>Every cup has a name. <code class="contract-hint">GET · POST · PUT · DELETE /api/customers</code></p>
        </div>
        <span class="page-count" role="status">{{ customers.loading.value ? "Loading…" : plural(customers.data.value.length, "customer") }}</span>
      </div>

      <div class="two-columns">
        <form class="card customer-form" @submit.prevent="save">
          <span class="card-kicker">{{ form.id === null ? "POST /api/customers" : "PUT /api/customers/" + form.id }}</span>
          <h2>{{ form.id === null ? "New customer" : "Edit customer " + form.id }}</h2>
          <label for="customer-name">Name</label>
          <input id="customer-name" v-model="form.name" type="text" autocomplete="off" placeholder="e.g. Li Wei">
          <fieldset class="choice-row">
            <legend>Type</legend>
            <label v-for="type in CUSTOMER_TYPES" :key="type" class="choice-pill">
              <input v-model="form.type" type="radio" name="customer-type" :value="type">
              <span>{{ type }}</span>
            </label>
          </fieldset>
          <p class="form-note">The page sends what you type, even an empty name: your API must answer 400 INVALID_DATA.</p>
          <div class="form-actions">
            <button class="button-dark" type="submit" :disabled="saving">{{ form.id === null ? "Add customer" : "Save" }}</button>
            <button v-if="form.id !== null" class="button-light" type="button" @click="cancelEdit">Cancel</button>
          </div>
        </form>

        <div class="card">
          <ErrorBanner v-if="customers.error.value" :error="customers.error.value" retry @retry="customers.load" />
          <ErrorBanner v-if="actionError" :error="actionError" />
          <p v-if="notice" class="success-note" role="status">{{ notice }}</p>
          <table class="data-table">
            <caption>Customers</caption>
            <thead><tr><th scope="col">Id</th><th scope="col">Name</th><th scope="col">Type</th><th scope="col"><span class="sr-only">Actions</span></th></tr></thead>
            <tbody>
              <tr v-for="customer in customers.data.value" :key="customer.id">
                <td>{{ customer.id }}</td>
                <th scope="row">{{ customer.name }}</th>
                <td><span class="type-pill">{{ customer.type }}</span></td>
                <td class="row-actions">
                  <button type="button" @click="viewHistory(customer)">History</button>
                  <button type="button" @click="edit(customer)">Edit</button>
                  <button type="button" :disabled="saving" @click="remove(customer)">Delete</button>
                </td>
              </tr>
            </tbody>
          </table>
          <p v-if="!customers.loading.value && !customers.error.value && customers.data.value.length === 0" class="empty-state">
            No customer yet. Add the first one.
          </p>
        </div>
      </div>

      <section v-if="historyCustomer" class="card history-panel" aria-live="polite">
        <div class="history-header">
          <div>
            <span class="card-kicker">{{ "GET /api/customers/" + historyCustomer.id + "/orders" }}</span>
            <h2>{{ historyCustomer.name }} · Order history</h2>
          </div>
          <div class="history-actions">
            <span class="page-count">{{ historyLoading ? "Loading…" : plural(historyOrders.length, "order") }}</span>
            <button class="button-light" type="button" @click="closeHistory">Close</button>
          </div>
        </div>
        <ErrorBanner v-if="historyError" :error="historyError" retry @retry="viewHistory(historyCustomer)" />
        <table v-else-if="!historyLoading && historyOrders.length > 0" class="data-table">
          <caption>Orders for {{ historyCustomer.name }} (newest first)</caption>
          <thead>
            <tr>
              <th scope="col">Order</th>
              <th scope="col">Status</th>
              <th scope="col">Created</th>
              <th scope="col">Cups</th>
              <th scope="col">Total</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in historyOrders" :key="order.id">
              <th scope="row">#{{ order.id }}</th>
              <td><span class="type-pill">{{ order.status }}</span></td>
              <td>{{ formatDateTime(order.createdAt) }}</td>
              <td>
                <span v-if="!order.cups?.length">—</span>
                <div v-for="cup in order.cups" :key="cup.id">{{ cup.drinkName }} ({{ describeCup(cup) }})</div>
              </td>
              <td>
                <strong>{{ formatFen(order.totalFen) }}</strong>
                <span v-if="order.promotion && order.promotion !== 'NONE'" class="type-pill">{{ order.promotion }}</span>
              </td>
            </tr>
          </tbody>
        </table>
        <p v-else-if="!historyLoading" class="empty-state">No orders yet for this customer.</p>
      </section>
    </section>
  `,
};
