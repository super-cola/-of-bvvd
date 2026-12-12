// ------------------------------------------------------------------
// PAGE: API check, at #/status
// What it does: Sends the GET requests of the contract and shows what your API answers.
// It calls: all the GET requests (all the calls are in js/api.js)
// To change it: You do not need to change this page. Use it to test your API.
// ------------------------------------------------------------------
import { computed, onMounted, ref } from "vue";
import { api, send } from "../api.js";
import { API_URL } from "../config.js";
import { t } from "../i18n.js";

// Read-only checks of the contract: only GET requests, nothing changes in your database.

// Each check returns "" when the JSON follows the contract, or a short sentence that says what is wrong.

function missingField(object, fields) {
  if (object === null || typeof object !== "object") {
    return "?";
  }
  return fields.find((field) => !(field in object)) ?? "";
}

function listProblem(list, itemName, fields, expectedCount) {
  if (!Array.isArray(list)) {
    return "the JSON is not a list";
  }
  if (expectedCount !== undefined && list.length !== expectedCount) {
    return `${list.length} ${itemName}s, not ${expectedCount}`;
  }
  const missing = list.map((item) => missingField(item, fields)).find((field) => field !== "");
  return missing ? `one ${itemName} has no field ${missing}` : "";
}

function objectProblem(object, fields) {
  const missing = missingField(object, fields);
  return missing ? `the JSON has no field ${missing}` : "";
}

const isSortedByPrice = (drinks) => drinks.every((drink, index) => index === 0 || drinks[index - 1].priceMFen <= drink.priceMFen);

const CHECKS = [
  { level: "Level 1", path: "/drinks", expected: "200, 5 drinks, cheapest first",
    problem: (drinks) => listProblem(drinks, "drink", ["id", "name", "kind", "priceMFen", "priceLFen"], 5)
      || (isSortedByPrice(drinks) ? "" : "the drinks are not sorted: cheapest first") },
  { level: "Level 1", path: "/drinks/D03", expected: "200, Mango Fruit Tea, priceLFen 2200",
    problem: (drink) => objectProblem(drink, ["id", "name", "kind", "priceMFen", "priceLFen"])
      || (drink.priceLFen === 2200 ? "" : `priceLFen is ${drink.priceLFen}, not 2200`) },
  { level: "Level 1", path: "/drinks/D99", expected: "404 UNKNOWN_DRINK", error: [404, "UNKNOWN_DRINK"] },
  { level: "Level 1", path: "/toppings", expected: "200, 4 toppings with code and priceFen",
    problem: (toppings) => listProblem(toppings, "topping", ["code", "priceFen"], 4) },
  { level: "Level 1", path: "/customers", expected: "200, a list",
    problem: (customers) => listProblem(customers, "customer", ["id", "name", "type"]) },
  { level: "Level 1", path: "/customers/999999", expected: "404 UNKNOWN_CUSTOMER", error: [404, "UNKNOWN_CUSTOMER"] },
  { level: "Level 2", path: "/orders", expected: "200, a list of orders with their cups",
    problem: (orders) => listProblem(orders, "order", ["id", "customerId", "status", "cups"]) },
  { level: "Level 2", path: "/orders?status=PAID", expected: "200, only PAID orders",
    problem: (orders) => listProblem(orders, "order", ["id", "status"])
      || (orders.every((order) => order.status === "PAID") ? "" : "an order is not PAID") },
  { level: "Level 2", path: "/orders/999999", expected: "404 UNKNOWN_ORDER", error: [404, "UNKNOWN_ORDER"] },
  { level: "Bonus", path: "/report", expected: "401 OWNER_AUTH_REQUIRED",
    request: () => api.report(), error: [401, "OWNER_AUTH_REQUIRED"] },
];

const LEVELS = ["Level 1", "Level 2", "Bonus"];

async function runCheck(check) {
  try {
    const data = await (check.request ? check.request() : send("GET", check.path));
    if (check.error) {
      return { passed: false, answer: "200: it should be an error" };
    }
    const problem = check.problem(data);
    return problem === ""
      ? { passed: true, answer: "200" }
      : { passed: false, answer: `200, but ${problem}` };
  } catch (error) {
    const answer = `${error.status || "no answer"} ${error.code}`;
    const passed = Boolean(check.error) && error.status === check.error[0] && error.code === check.error[1];
    return { passed, answer, message: passed ? "" : error.message };
  }
}

export default {
  name: "StatusPage",
  setup() {
    const results = ref(CHECKS.map((check) => ({ ...check, state: "waiting" })));
    const running = ref(false);

    async function runAll() {
      running.value = true;
      for (const result of results.value) {
        result.state = "running";
        Object.assign(result, await runCheck(result), { state: "done" });
      }
      running.value = false;
    }
    onMounted(runAll);

    // "Level 1: 6 / 6" for each level, once every check is done.
    const summary = computed(() => LEVELS.map((level) => {
      const checks = results.value.filter((result) => result.level === level);
      const passed = checks.filter((result) => result.passed).length;
      return { level, passed, total: checks.length, complete: passed === checks.length };
    }));
    const allDone = computed(() => results.value.every((result) => result.state === "done"));

    return { results, running, runAll, summary, allDone, API_URL, t };
  },
  template: `
    <section class="page" aria-labelledby="status-title">
      <div class="page-intro">
        <div>
          <h1 id="status-title">{{ t('status.title') }}</h1>
          <p>{{ t('status.subtitle') }} <code class="contract-hint">{{ API_URL }}</code>. {{ t('status.readonly') }}</p>
        </div>
        <button class="button-dark" type="button" :disabled="running" @click="runAll">{{ t('status.runAgain') }} <span aria-hidden="true">↻</span></button>
      </div>

      <div class="card">
        <p v-if="allDone" class="status-summary" role="status">
          <span v-for="line in summary" :key="line.level" class="status-pill" :data-complete="line.complete">
            {{ line.level }}: {{ line.passed }} / {{ line.total }}
          </span>
        </p>
        <table class="data-table status-table">
          <caption>Contract checks</caption>
          <thead><tr><th scope="col">Level</th><th scope="col">Request</th><th scope="col">Expected</th><th scope="col">Your API</th></tr></thead>
          <tbody>
            <tr v-for="result in results" :key="result.path" :data-state="result.state" :data-passed="result.passed">
              <td>{{ result.level }}</td>
              <th scope="row"><code>GET /api{{ result.path }}</code></th>
              <td>{{ result.expected }}</td>
              <td class="status-answer">
                <span v-if="result.state !== 'done'">{{ result.state === "running" ? "…" : "" }}</span>
                <template v-else>
                  <strong>{{ result.passed ? "✓" : "✗" }} {{ result.answer }}</strong>
                  <small v-if="result.message">{{ result.message }}</small>
                </template>
              </td>
            </tr>
          </tbody>
        </table>
        <p class="form-note">The POST, PUT and DELETE requests change your data: test them from the pages, or with REST Client.</p>
      </div>
    </section>
  `,
};
