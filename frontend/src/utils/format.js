// small helpers for showing money, dates and stock status

const money = new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    minimumFractionDigits: 2,
});

export const formatMoney = (n) => money.format(Number(n ?? 0));

export const formatDate = (s) =>
    s ? new Date(s).toLocaleString("en-IN", { dateStyle: "medium", timeStyle: "short" }) : "—";

// OUT = nothing left, LOW = at or below the reorder level, OK = fine
export const stockStatus = (quantity, reorderLevel) => {
    if (quantity <= 0) return "OUT";
    if (quantity <= reorderLevel) return "LOW";
    return "OK";
};

// roles that can open each page
export const ADMIN_ONLY = ["ADMIN"];
export const EVERYONE = ["ADMIN", "CASHIER"];
