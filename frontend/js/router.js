import { reactive } from "vue";

// A tiny router: the page is in the hash of the URL, like #/orders?id=3.
// No routing on the server: a static file server like jwebserver is enough.

export const route = reactive({ path: "/", query: {} });

function readLocation() {
  const [path, search = ""] = window.location.hash.slice(1).split("?");
  route.path = path || "/";
  route.query = Object.fromEntries(new URLSearchParams(search));
}

export function linkTo(path, query = {}) {
  const search = new URLSearchParams(query).toString();
  return `#${path}${search ? `?${search}` : ""}`;
}

export function goTo(path, query) {
  window.location.hash = linkTo(path, query);
}

window.addEventListener("hashchange", readLocation);
readLocation();
