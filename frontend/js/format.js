import { locale } from "./i18n.js";

// Money is always an integer in fen: 1400 = ¥14.00.
export function formatFen(fen) {
  return Number.isFinite(fen) ? `¥${(fen / 100).toFixed(2)}` : "—";
}

export function formatDateTime(isoText) {
  if (!isoText) {
    return "—";
  }
  const date = new Date(isoText);
  if (Number.isNaN(date.getTime())) {
    return isoText;
  }
  return date.toLocaleString(locale.value === "zh" ? "zh-CN" : "en-GB", {
    day: "numeric", month: "short", year: "numeric", hour: "2-digit", minute: "2-digit",
  });
}

const KIND_LABELS = {
  en: { DRINK: "Milk tea", FRUIT_TEA: "Fruit tea", SMOOTHIE: "Smoothie" },
  zh: { DRINK: "经典奶茶", FRUIT_TEA: "鲜果茶", SMOOTHIE: "冰沙" },
};
const ICE_LABELS = {
  en: { HOT: "Hot", NONE: "No ice", LESS: "Less ice", NORMAL: "Normal ice" },
  zh: { HOT: "热饮", NONE: "去冰", LESS: "少冰", NORMAL: "正常冰" },
};
const TOPPING_LABELS = {
  en: { PEARL: "Pearls", COCONUT: "Coconut jelly", PUDDING: "Pudding", REDBEAN: "Red beans" },
  zh: { PEARL: "珍珠", COCONUT: "椰果", PUDDING: "布丁", REDBEAN: "红豆" },
};
const STATUS_LABELS = {
  en: { NEW: "NEW", PAID: "PAID", CANCELLED: "CANCELLED" },
  zh: { NEW: "待支付", PAID: "已支付", CANCELLED: "已取消" },
};
const CUSTOMER_TYPE_LABELS = {
  en: { STUDENT: "STUDENT", REGULAR: "REGULAR" },
  zh: { STUDENT: "学生", REGULAR: "普通顾客" },
};

export const ICE_VALUES = Object.keys(ICE_LABELS.en);
export const SIZES = ["M", "L"];
export const ORDER_STATUSES = ["NEW", "PAID", "CANCELLED"];
export const CUSTOMER_TYPES = ["STUDENT", "REGULAR"];

export const plural = (count, word) =>
  locale.value === "zh" ? `${count} ${word}` : `${count} ${count === 1 ? word : `${word}s`}`;

export const kindLabel = (kind) => KIND_LABELS[locale.value]?.[kind] ?? kind;
export const iceLabel = (ice) => ICE_LABELS[locale.value]?.[ice] ?? ice;
export const toppingLabel = (code) => TOPPING_LABELS[locale.value]?.[code] ?? code;
export const statusLabel = (status) => STATUS_LABELS[locale.value]?.[status] ?? status;
export const customerTypeLabel = (type) => CUSTOMER_TYPE_LABELS[locale.value]?.[type] ?? type;

export function describeCup(cup) {
  const emptyTopping = locale.value === "zh" ? "无加料" : "No topping";
  const toppings = cup.toppings?.length ? cup.toppings.map(toppingLabel).join(", ") : emptyTopping;
  const sizePrefix = locale.value === "zh" ? `${cup.size}杯` : `Size ${cup.size}`;
  return `${sizePrefix} · ${iceLabel(cup.ice)} · ${toppings}`;
}

export const drinkImage = (drinkId) => `images/drinks/${drinkId}.png`;
export const toppingImage = (code) => `images/toppings/${code}.png`;
