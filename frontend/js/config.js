// ==================================================================
//  START HERE. Most changes to the frontend are in this file.
//  Change a value, save, reload the page in the browser (F5).
// ==================================================================

// Where your Spring Boot API runs. Same-origin /api behind nginx (:8088), :8080 directly on :5500.
export const API_URL = window.location.port === "8088" ? "/api" : "http://localhost:8080/api";

// The name of your shop: in the header, the footer and the tab of the browser.
export const SHOP_NAME = "Bubble & Co";

// The text at the bottom of every page.
export const FOOTER_TEXT = "Bubble & Co · a frontend for your Spring Boot API";

// The drink of the day, in the banner of the home page: the id of a drink, like "D01".
export const FEATURED_DRINK_ID = "D05";

// The links at the top of the page. To hide a page, put // in front of its line.
// The pages themselves are in js/pages/.
export const MENU_LINKS = [
  { path: "/", label: "Home" },
  { path: "/menu", label: "Menu" },
  { path: "/counter", label: "Counter" },
  { path: "/orders", label: "Orders" },
  { path: "/customers", label: "Customers" },
  { path: "/report", label: "Report" },
  { path: "/status", label: "API check" },
];
