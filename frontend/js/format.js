// Money is always an integer in fen: 1400 = ¥14.00.
export function formatFen(fen) {
  return Number.isFinite(fen) ? `¥${(fen / 100).toFixed(2)}` : "—";
}

export function formatDateTime(isoText) {
  if (!isoText) {
    return "—";
  }
  const date = new Date(isoText);
  return Number.isNaN(date.getTime()) ? isoText : date.toLocaleString("en-GB", {
    day: "numeric", month: "short", year: "numeric", hour: "2-digit", minute: "2-digit",
  });
}

const KIND_LABELS = { DRINK: "Milk tea", FRUIT_TEA: "Fruit tea", SMOOTHIE: "Smoothie" };
const ICE_LABELS = { HOT: "Hot", NONE: "No ice", LESS: "Less ice", NORMAL: "Normal ice" };
const TOPPING_LABELS = { PEARL: "Pearls", COCONUT: "Coconut jelly", PUDDING: "Pudding", REDBEAN: "Red beans" };

export const ICE_VALUES = Object.keys(ICE_LABELS);
export const SIZES = ["M", "L"];
export const ORDER_STATUSES = ["NEW", "PAID", "CANCELLED"];
export const CUSTOMER_TYPES = ["STUDENT", "REGULAR"];

export const plural = (count, word) => `${count} ${count === 1 ? word : `${word}s`}`;

export const kindLabel = (kind) => KIND_LABELS[kind] ?? kind;
export const iceLabel = (ice) => ICE_LABELS[ice] ?? ice;
export const toppingLabel = (code) => TOPPING_LABELS[code] ?? code;

export function describeCup(cup) {
  const toppings = cup.toppings?.length ? cup.toppings.map(toppingLabel).join(", ") : "No topping";
  return `Size ${cup.size} · ${iceLabel(cup.ice)} · ${toppings}`;
}

export const drinkImage = (drinkId) => `images/drinks/${drinkId}.png`;
export const toppingImage = (code) => `images/toppings/${code}.png`;
