import { computed } from "vue";
import DrinkImage from "./DrinkImage.js";
import { formatFen, formatDateTime, describeCup } from "../format.js";
import { SHOP_NAME } from "../config.js";

// One order, as GET /api/orders/{id} returns it. Every price comes from your API: the page computes nothing.
export default {
  name: "OrderReceipt",
  components: { DrinkImage },
  props: {
    order: { type: Object, required: true },
    customerName: { type: String, default: "" },
    busy: { type: Boolean, default: false },
  },
  emits: ["pay", "cancel"],
  setup(props) {
    const cups = computed(() => props.order.cups ?? []);
    const isPaid = computed(() => props.order.status === "PAID");
    const canChange = computed(() => props.order.status === "NEW");
    return { cups, isPaid, canChange, formatFen, formatDateTime, describeCup, SHOP_NAME };
  },
  template: `
    <section class="receipt" :aria-label="'Order ' + order.id">
      <div class="receipt-top">
        <div>
          <span class="receipt-label">{{ SHOP_NAME }} receipt</span>
          <h2>Order {{ order.id }}</h2>
        </div>
        <span class="status-pill" :data-status="order.status">{{ order.status }}</span>
      </div>
      <dl class="receipt-meta">
        <div><dt>Customer</dt><dd>{{ customerName || ('#' + order.customerId) }}</dd></div>
        <div><dt>Created</dt><dd>{{ formatDateTime(order.createdAt) }}</dd></div>
        <div><dt>Promotion</dt><dd>{{ order.promotion ?? "—" }}</dd></div>
      </dl>
      <div class="receipt-items-heading">
        <h3>Cups</h3>
        <span>{{ cups.length }} {{ cups.length === 1 ? "cup" : "cups" }}</span>
      </div>
      <ul class="receipt-items">
        <li v-for="cup in cups" :key="cup.id" class="receipt-item">
          <span class="receipt-item-visual"><DrinkImage :drink-id="cup.drinkId" :name="cup.drinkName" /></span>
          <span class="receipt-item-info"><strong>{{ cup.drinkName }}</strong><span>{{ describeCup(cup) }}</span></span>
          <strong class="receipt-item-price">{{ formatFen(cup.priceFen) }}</strong>
        </li>
        <li v-if="cups.length === 0" class="receipt-empty">No cup in this order.</li>
      </ul>
      <dl class="receipt-totals">
        <div><dt>Subtotal</dt><dd>{{ formatFen(order.subtotalFen) }}</dd></div>
        <div><dt>Discount</dt><dd>− {{ formatFen(order.discountFen) }}</dd></div>
        <div class="receipt-total"><dt>Total</dt><dd>{{ formatFen(order.totalFen) }}</dd></div>
      </dl>
      <p v-if="!isPaid" class="receipt-note">Subtotal, discount and total are computed by your API when the order is paid.</p>
      <div v-if="canChange" class="receipt-actions">
        <button class="button-dark" type="button" :disabled="busy" @click="$emit('pay')">Pay</button>
        <button class="button-light" type="button" :disabled="busy" @click="$emit('cancel')">Cancel the order</button>
      </div>
    </section>
  `,
};
