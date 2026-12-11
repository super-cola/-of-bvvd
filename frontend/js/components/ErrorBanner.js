import { t } from "../i18n.js";

// Shows an API error as the frontend developer sees it: the request, the code, the message.
export default {
  name: "ErrorBanner",
  props: {
    error: { type: Object, required: true },
    retry: { type: Boolean, default: false },
  },
  emits: ["retry"],
  setup: () => ({ t }),
  template: `
    <div class="error-banner" role="alert">
      <p class="error-banner-request" v-if="error.request">
        <code>{{ error.request }}</code>
        <span aria-hidden="true">→</span>
        <strong>{{ error.status || "no answer" }}</strong>
        <code class="error-banner-code">{{ error.code }}</code>
      </p>
      <p class="error-banner-message">{{ error.message }}</p>
      <button v-if="retry" type="button" @click="$emit('retry')">{{ t('common.tryAgain') }}</button>
    </div>
  `,
};
