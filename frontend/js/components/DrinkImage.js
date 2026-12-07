import { ref, watch } from "vue";
import { drinkImage } from "../format.js";

// The photo of a drink, from images/drinks/<id>.png. No photo: the first letter of its name.
export default {
  name: "DrinkImage",
  props: {
    drinkId: { type: String, required: true },
    name: { type: String, default: "" },
  },
  setup(props) {
    const missing = ref(false);
    watch(() => props.drinkId, () => { missing.value = false; });
    return { missing, drinkImage };
  },
  template: `
    <span v-if="missing" class="drink-image-missing" aria-hidden="true">{{ name.charAt(0) || "?" }}</span>
    <img v-else :src="drinkImage(drinkId)" alt="" loading="lazy" @error="missing = true">
  `,
};
