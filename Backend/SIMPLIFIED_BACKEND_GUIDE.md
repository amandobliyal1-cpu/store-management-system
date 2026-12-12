# Smart Retail POS — Simplified Backend

This version keeps the original `com.store` package and the familiar Spring Boot layers:

`Controller -> Service -> Repository -> Entity / DTO`

## Kept modules

1. Authentication — JWT login, BCrypt password hashing, initial ADMIN bootstrap.
2. Users — ADMIN creates users, lists users, changes role and activates/deactivates accounts.
3. Categories — ADMIN manages categories; both roles can view.
4. Products — ADMIN manages products; both roles can view.
5. Inventory — ADMIN adds/removes stock; both roles can view stock and low-stock items.
6. Customers — both roles can create/search customers.
7. Sales / POS — both roles can create bills; ADMIN sees all sales, CASHIER sees only their own sales. Stock is deducted at checkout.
8. Returns — CASHIER requests a return (PENDING, no stock movement). ADMIN approves/rejects requests or creates a direct return (APPROVED and stock restored immediately).
9. Dashboard — ADMIN only.

## Removed from the application

Suppliers, purchase orders, expenses, profit/loss, product price-policy module, festival promotions, checkout discounts, sale void endpoint, manager role and cashier limits.

Legacy database columns (including the old cashier-limit column) are intentionally left mapped/in place to avoid destructive schema changes; cashier limits are no longer used. Run `database/simplify-roles.sql` before the first startup against an existing database so old `MANAGER` accounts become `ADMIN` before Hibernate reads the new two-value role enum. The old `VOIDED` sale enum value remains readable for existing data, but there is no longer an endpoint to void sales.

## Configuration

Set these environment variables before starting:

- `DB_URL` — e.g. `jdbc:mysql://localhost:3306/store_management_db`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET` — Base64URL secret containing at least 32 random bytes
- `ADMIN_USERNAME`, `ADMIN_PASSWORD` — used when no ADMIN account exists; `ADMIN_EMAIL` and `ADMIN_PHONE` are optional contact details
- `SHOW_SQL` — optional, defaults to false

Do not put real credentials in `application.properties` or commit them to Git.

## Important API permissions

| Feature | ADMIN | CASHIER |
|---|---|---|
| Create/manage users | Yes | No |
| Manage categories/products | Yes | No |
| View categories/products | Yes | Yes |
| Stock-in / stock-out | Yes | No |
| View inventory | Yes | Yes |
| Customers | Full | Add/search |
| Create sale | Yes | Yes |
| Sales history | All sales | Own sales only |
| Request return | Yes (directly approved) | Own sales only (pending) |
| Approve/reject returns | Yes | No |
| Dashboard | Yes | No |

## Build

Use Java 21 and run `mvnw.cmd clean test` on Windows or `./mvnw clean test` on macOS/Linux. Configure the environment variables first. The current editing environment may not have Maven Central network access, so a local build is required to verify dependency resolution.
