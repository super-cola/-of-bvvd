import { API_URL } from "./config.js";

// Every call to the API goes through this file: one place to read the contract.

export class ApiError extends Error {
  constructor(request, status, code, message) {
    super(message);
    this.request = request;
    this.status = status;
    this.code = code;
  }
}

const HINTS = {
  404: "Not found. Is this URL in your API yet? Check the verb and the path.",
  405: "Method not allowed. Check the verb: GET, POST, PUT or DELETE.",
  415: "Unsupported media type. Does your controller read @RequestBody?",
  500: "Server error. Read the terminal of your API: the real message is there.",
};

export async function send(method, path, body, headers) {
  const request = `${method} /api${path}`;
  const response = await callApi(method, path, body, request, headers);
  const data = await readJson(response, request);
  if (!response.ok) {
    throw toApiError(request, response.status, data);
  }
  return data;
}

async function callApi(method, path, body, request, headers) {
  const options = { method, headers };
  if (body !== undefined) {
    options.headers = { ...headers, "Content-Type": "application/json" };
    options.body = JSON.stringify(body);
  }
  try {
    return await fetch(API_URL + path, options);
  } catch {
    throw new ApiError(request, 0, "NO_ANSWER",
      `No answer from ${API_URL}. Is your API started? ` +
      `Does CorsConfig allow ${window.location.origin}? Press F12, tab Console.`);
  }
}

async function readJson(response, request) {
  const text = await response.text();
  if (text === "") {
    return null;
  }
  try {
    return JSON.parse(text);
  } catch {
    if (!response.ok) {
      return null;
    }
    throw new ApiError(request, response.status, "NOT_JSON", "The answer is not JSON.");
  }
}

function toApiError(request, status, data) {
  if (followsContract(data)) {
    return new ApiError(request, status, data.error, data.message);
  }
  const hint = HINTS[status] ?? "This error does not follow the contract: {status, error, message}.";
  return new ApiError(request, status, `HTTP_${status}`, hint);
}

function followsContract(data) {
  return data !== null
    && typeof data.error === "string"
    && /^[A-Z_]+$/.test(data.error)
    && typeof data.message === "string";
}

export const api = {
  drinks: () => send("GET", "/drinks"),
  drink: (id) => send("GET", `/drinks/${id}`),
  toppings: () => send("GET", "/toppings"),

  customers: () => send("GET", "/customers"),
  suggestion: (id) => send("GET", `/customers/${id}/suggestion`),
  customer: (id) => send("GET", `/customers/${id}`),
  createCustomer: (customer) => send("POST", "/customers", customer),
  updateCustomer: (id, customer) => send("PUT", `/customers/${id}`, customer),
  deleteCustomer: (id) => send("DELETE", `/customers/${id}`),

  orders: (status) => send("GET", status ? `/orders?status=${status}` : "/orders"),
  order: (id) => send("GET", `/orders/${id}`),
  createOrder: (customerId) => send("POST", "/orders", { customerId }),
  addCup: (orderId, cup) => send("POST", `/orders/${orderId}/cups`, cup),
  payOrder: (id) => send("POST", `/orders/${id}/pay`),
  cancelOrder: (id) => send("POST", `/orders/${id}/cancel`),

  report: (password) => {
    const headers = { "X-Requested-With": "XMLHttpRequest" };
    if (password !== undefined) {
      const bytes = new TextEncoder().encode(`owner:${password}`);
      headers.Authorization = "Basic " + btoa(String.fromCharCode(...bytes));
    }
    return send("GET", "/report", undefined, headers);
  },
};
