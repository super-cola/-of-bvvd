import { ref, watch } from "vue";
import { route, linkTo } from "../router.js";
import { MENU_LINKS, SHOP_NAME } from "../config.js";
import { locale, t, toggleLocale } from "../i18n.js";

// The bar at the top of every page: the name of the shop, the links, and the language switch.
// The links and the name are in js/config.js.

const LINKS = MENU_LINKS;

export default {
  name: "SiteHeader",
  setup() {
    const menuOpen = ref(false);
    watch(() => route.path, () => { menuOpen.value = false; });
    const isActive = (path) => route.path === path;
    return { LINKS, SHOP_NAME, menuOpen, isActive, linkTo, locale, t, toggleLocale };
  },
  template: `
    <header class="site-header">
      <a class="site-brand" :href="linkTo('/')" :aria-label="SHOP_NAME">
        <span class="site-brand-mark" aria-hidden="true"><span class="brand-straw"></span><span class="brand-cup"><i></i><i></i></span></span>
        <span>{{ SHOP_NAME }}</span>
      </a>
      <button class="site-menu-toggle" type="button" aria-controls="site-navigation"
              :aria-expanded="menuOpen" :aria-label="t('header.menuAria')" @click="menuOpen = !menuOpen">
        <span></span><span></span><span></span>
      </button>
      <nav id="site-navigation" class="site-navigation" :class="{ open: menuOpen }" aria-label="Main navigation">
        <a v-for="link in LINKS" :key="link.path" :href="linkTo(link.path)"
           :class="{ active: isActive(link.path) }" :aria-current="isActive(link.path) ? 'page' : null">{{ t('nav.' + link.path) }}</a>
      </nav>
      <div class="header-tools">
        <button class="lang-toggle" type="button" :aria-label="t('header.langAria')" @click="toggleLocale">
          <span :class="{ active: locale === 'en' }">English</span>
          <span aria-hidden="true">/</span>
          <span :class="{ active: locale === 'zh' }">中文</span>
        </button>
        <a class="header-action" :href="linkTo('/counter')">{{ t('header.newOrder') }}</a>
      </div>
    </header>
  `,
};
