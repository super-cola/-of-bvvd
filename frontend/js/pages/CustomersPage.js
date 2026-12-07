// ------------------------------------------------------------------
// PAGE: Customers, at #/customers
// What it does: List, add, edit and delete customers.
// It calls: GET /api/customers · POST /api/customers · PUT /api/customers/{id} · DELETE /api/customers/{id} (all the calls are in js/api.js)
// To change it: The texts are in the template below.
// ------------------------------------------------------------------
import { onMounted, reactive, ref } from "vue";
import { api } from "../api.js";
import { CUSTOMER_TYPES, plural } from "../format.js";
import { useRequest } from "../use-request.js";
import ErrorBanner from "../components/ErrorBanner.js";

const emptyForm = () => ({ id: null, name: "", type: "STUDENT" });

export default {
  name: "CustomersPage",
  components: { ErrorBanner },
  setup() {
    const customers = useRequest(api.customers, []);
    const form = reactive(emptyForm());
    const saving = ref(false);
    const actionError = ref(null);
    const notice = ref("");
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

    function remove(customer) {
      if (window.confirm(`Delete ${customer.name}?`)) {
        run(() => api.deleteCustomer(customer.id), `${customer.name} is deleted.`);
      }
    }

    function cancelEdit() {
      Object.assign(form, emptyForm());
    }

    return { customers, form, saving, actionError, notice, CUSTOMER_TYPES, plural, save, edit, remove, cancelEdit };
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
    </section>
  `,
};
