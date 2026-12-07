import { ref, watch } from "vue";
import { route, linkTo } from "../router.js";
import { MENU_LINKS, SHOP_NAME } from "../config.js";

// The bar at the top of every page: the name of the shop and the links.
// The links and the name are in js/config.js.

const LINKS = MENU_LINKS;

export default {
  name: "SiteHeader",
  setup() {
    const menuOpen = ref(false);
    watch(() => route.path, () => { menuOpen.value = false; });
    const isActive = (path) => route.path === path;
    return { LINKS, SHOP_NAME, menuOpen, isActive, linkTo };
  },
  template: `
    <header class="site-header">
      <a class="site-brand" :href="linkTo('/')" :aria-label="SHOP_NAME + ' home'">
        <span class="site-brand-mark" aria-hidden="true"><span class="brand-straw"></span><span class="brand-cup"><i></i><i></i></span></span>
        <span>{{ SHOP_NAME }}</span>
      </a>
      <button class="site-menu-toggle" type="button" aria-controls="site-navigation"
              :aria-expanded="menuOpen" aria-label="Open navigation" @click="menuOpen = !menuOpen">
        <span></span><span></span><span></span>
      </button>
      <nav id="site-navigation" class="site-navigation" :class="{ open: menuOpen }" aria-label="Main navigation">
        <a v-for="link in LINKS" :key="link.path" :href="linkTo(link.path)"
           :class="{ active: isActive(link.path) }" :aria-current="isActive(link.path) ? 'page' : null">{{ link.label }}</a>
      </nav>
      <a class="header-action" :href="linkTo('/counter')">New order</a>
    </header>
  `,
};
