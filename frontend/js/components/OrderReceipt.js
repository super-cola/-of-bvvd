import { computed } from "vue";
import DrinkImage from "./DrinkImage.js";
import { formatFen, formatDateTime, describeCup, statusLabel } from "../format.js";
import { SHOP_NAME } from "../config.js";
import { pluralCount, t } from "../i18n.js";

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
    return { cups, isPaid, canChange, formatFen, formatDateTime, describeCup, statusLabel, pluralCount, SHOP_NAME, t };
  },
  template: `
    <section class="receipt" :aria-label="'Order ' + order.id">
      <div class="receipt-top">
        <div>
          <span class="receipt-label">{{ SHOP_NAME }} · {{ t('receipt.label') }}</span>
          <h2>{{ t('counter.orderWord') }} {{ order.id }}</h2>
        </div>
        <span class="status-pill" :data-status="order.status">{{ statusLabel(order.status) }}</span>
      </div>
      <dl class="receipt-meta">
        <div><dt>{{ t('receipt.customer') }}</dt><dd>{{ customerName || ('#' + order.customerId) }}</dd></div>
        <div><dt>{{ t('receipt.created') }}</dt><dd>{{ formatDateTime(order.createdAt) }}</dd></div>
        <div><dt>{{ t('receipt.promotion') }}</dt><dd>{{ order.promotion ?? "—" }}</dd></div>
      </dl>
      <div class="receipt-items-heading">
        <h3>{{ t('receipt.cups') }}</h3>
        <span>{{ pluralCount(cups.length, "cup") }}</span>
      </div>
      <ul class="receipt-items">
        <li v-for="cup in cups" :key="cup.id" class="receipt-item">
          <span class="receipt-item-visual"><DrinkImage :drink-id="cup.drinkId" :name="cup.drinkName" /></span>
          <span class="receipt-item-info"><strong>{{ cup.drinkName }}</strong><span>{{ describeCup(cup) }}</span></span>
          <strong class="receipt-item-price">{{ formatFen(cup.priceFen) }}</strong>
        </li>
        <li v-if="cups.length === 0" class="receipt-empty">{{ t('receipt.empty') }}</li>
      </ul>
      <dl class="receipt-totals">
        <div><dt>{{ t('receipt.subtotal') }}</dt><dd>{{ formatFen(order.subtotalFen) }}</dd></div>
        <div><dt>{{ t('receipt.discount') }}</dt><dd>− {{ formatFen(order.discountFen) }}</dd></div>
        <div class="receipt-total"><dt>{{ t('receipt.total') }}</dt><dd>{{ formatFen(order.totalFen) }}</dd></div>
      </dl>
      <p v-if="!isPaid" class="receipt-note">{{ t('receipt.note') }}</p>
      <div v-if="canChange" class="receipt-actions">
        <button class="button-dark" type="button" :disabled="busy" @click="$emit('pay')">{{ t('common.pay') }}</button>
        <button class="button-light" type="button" :disabled="busy" @click="$emit('cancel')">{{ t('common.cancelOrder') }}</button>
      </div>
    </section>
  `,
};
