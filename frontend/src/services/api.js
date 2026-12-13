import axios from "axios";

// All backend calls live in this one file (same idea as the shoe store api.js)

const TOKEN_KEY = "store.token";

const api = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL ?? "",
    headers: { "Content-Type": "application/json" },
    timeout: 20000,
});

// ---------- token helpers ----------
export const getToken = () => sessionStorage.getItem(TOKEN_KEY);
export const saveToken = (token) => sessionStorage.setItem(TOKEN_KEY, token);
export const clearToken = () => sessionStorage.removeItem(TOKEN_KEY);

// AuthContext gives us a function to call when the server says 401
let onUnauthorized = null;
export const setUnauthorizedHandler = (fn) => {
    onUnauthorized = fn;
};

// send the token with every request
api.interceptors.request.use((config) => {
    const token = getToken();
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

// turn every failure into a simple Error with a readable message
api.interceptors.response.use(
    (response) => response,
    (err) => {
        if (!err.response) {
            return Promise.reject(
                new Error("Unable to connect to the server. Please check your internet connection or try again later")
            );
        }

        const { status, data } = err.response;
        let message = `Request failed (${status})`;

        if (data && typeof data === "object") {
            if (typeof data.error === "string") {
                message = data.error;
            } else if (typeof data.message === "string") {
                message = data.message;
            } else if (status === 400) {
                // validation errors come back as { field: "message" }
                const parts = Object.entries(data)
                    .filter(([, v]) => typeof v === "string")
                    .map(([k, v]) => `${k}: ${v}`);
                if (parts.length > 0) message = parts.join(" · ");
            }
        }

            if (
                status === 401 &&
                onUnauthorized &&
                !err.config?.url?.includes("/api/auth/login")
            ) {
                onUnauthorized();
            }

        const error = new Error(message);
        error.status = status;
        return Promise.reject(error);
    }
);

// ---------- Auth ----------
export const login = async (username, password) => {
    try {
        const response = await api.post("/api/auth/login", {
            username,
            password
        });

        return response.data;
    } catch (err) {
        if (err.status === 401) {
            throw new Error("Invalid username or password. Please try again.");
        }

        throw err;
    }
};

// ---------- Products (this API wraps its answer in { data }) ----------
export const getProducts = () => api.get("/api/products").then((r) => r.data.data);
export const getProduct = (id) => api.get(`/api/products/${id}`).then((r) => r.data.data);
export const createProduct = (body) => api.post("/api/products", body).then((r) => r.data.data);
export const updateProduct = (id, body) => api.put(`/api/products/${id}`, body).then((r) => r.data.data);
export const deleteProduct = (id) => api.delete(`/api/products/${id}`);

// ---------- Categories ----------
export const getCategories = () => api.get("/api/categories").then((r) => r.data.data);
export const createCategory = (body) => api.post("/api/categories", body).then((r) => r.data.data);
export const deleteCategory = (id) => api.delete(`/api/categories/${id}`);

// ---------- Inventory ----------
export const getInventory = () => api.get("/api/inventory").then((r) => r.data);
export const getLowStock = () => api.get("/api/inventory/low-stock").then((r) => r.data);
export const createStockRecord = (productId, body) =>
    api.post(`/api/inventory/${productId}`, body).then((r) => r.data);
export const stockIn = (productId, quantity) =>
    api.post(`/api/inventory/${productId}/stock-in`, { quantity }).then((r) => r.data);
export const stockOut = (productId, quantity) =>
    api.post(`/api/inventory/${productId}/stock-out`, { quantity }).then((r) => r.data);

// ---------- Customers ----------
export const getCustomers = () => api.get("/api/customers").then((r) => r.data);
export const updateCustomer = (id, body) => api.put(`/api/customers/${id}`, body).then((r) => r.data);

// ---------- Sales ----------
export const getSales = () => api.get("/api/sales").then((r) => r.data);
export const getSalesByCustomer = (customerId) =>
    api.get(`/api/sales/customer/${customerId}`).then((r) => r.data);
export const createSale = (body) => api.post("/api/sales", body).then((r) => r.data);

// ---------- Demo card payment ----------
export const startDemoPayment = (amount) =>
    api.post("/api/payments/demo/start", { method: "CARD", amount }).then((r) => r.data);
export const confirmDemoPayment = (reference, otp) =>
    api.post("/api/payments/demo/confirm", { reference, otp }).then((r) => r.data);

// ---------- Returns ----------
export const getReturns = () => api.get("/api/sales-returns").then((r) => r.data);
export const getMyReturns = () => api.get("/api/sales-returns/my-requests").then((r) => r.data);
export const getReturnableItems = (invoiceNumber) =>
    api.get(`/api/sales-returns/invoice/${encodeURIComponent(invoiceNumber)}/returnable-items`).then((r) => r.data);
export const createReturn = (body) => api.post("/api/sales-returns", body).then((r) => r.data);


// ---------- Dashboard ----------
export const getDashboard = () => api.get("/api/dashboard").then((r) => r.data);
export const getBestSelling = () => api.get("/api/dashboard/best-selling-products").then((r) => r.data);

// ---------- Employees (users) ----------
export const getUsers = () => api.get("/api/users").then((r) => r.data);
export const createUser = (body) => api.post("/api/users", body).then((r) => r.data);
export const activateUser = (id) => api.patch(`/api/users/${id}/activate`).then((r) => r.data);
export const deactivateUser = (id) => api.patch(`/api/users/${id}/deactivate`).then((r) => r.data);
export const deleteUser = (id) => api.delete(`/api/users/${id}`);
