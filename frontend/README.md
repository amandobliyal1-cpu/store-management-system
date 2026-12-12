# Store Manager – Frontend

React + Vite + Bootstrap 5, written in the same simple style as the shoe-store UI
(plain function components, `useState` / `useEffect`, one `api.js` for all backend calls).

## Run

```
npm install
npm run dev
```

Vite proxies `/api` to `http://localhost:8080` (Spring Boot). Leave `VITE_API_BASE_URL` empty to use the proxy.

## Folders

```
src/
  Component/   Navbar, Modal, DataTable, Receipt, StockBadge, ProtectedRoute
  context/     AuthContext (login, logout, current user)
  pages/       Login, Dashboard, POS, Sales, Returns, Products, Inventory, Customers, Employees
  services/    api.js  (every backend call)
  utils/       format.js (money, dates, stock status)
```

## Who can open what

| Page | ADMIN | CASHIER |
|------|:-----:|:-------:|
| Dashboard, Customers, Employees | yes | – |
| POS, Sales, Returns | yes | yes |
| Products, Inventory | edit | view only |
