import { useEffect, useState } from "react";
import {
    getProducts,
    getCategories,
    getInventory,
    createSale,
    startDemoPayment,
    confirmDemoPayment,
} from "../services/api";
import { formatMoney, stockStatus } from "../utils/format";
import Modal from "../Component/Modal";
import Receipt from "../Component/Receipt";

// round to 2 decimals so money does not show 10.299999
const round2 = (n) => Math.round((n + Number.EPSILON) * 100) / 100;

function POS() {

    const [products, setProducts] = useState([]);
    const [categories, setCategories] = useState([]);
    const [inventory, setInventory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState(null); // { type, text }

    const [search, setSearch] = useState("");
    const [categoryId, setCategoryId] = useState(null);

    // the cart is a list of { product, qty }
    const [cart, setCart] = useState([]);

    // customer details
    const [customer, setCustomer] = useState({ name: "", phone: "", email: "" });
    const [customerErrors, setCustomerErrors] = useState({});

    // payment popup
    const [showPayment, setShowPayment] = useState(false);
    const [paymentMethod, setPaymentMethod] = useState("CASH");
    const [paymentIntent, setPaymentIntent] = useState(null); // demo card payment
    const [otp, setOtp] = useState("");
    const [paymentVerified, setPaymentVerified] = useState(false);
    const [busy, setBusy] = useState(false);

    // receipt popup (after a sale)
    const [receipt, setReceipt] = useState(null);

    const loadStock = () => {
        getInventory()
            .then(setInventory)
            .catch((err) => setError(err.message));
    };

    useEffect(() => {
        Promise.all([getProducts(), getCategories(), getInventory()])
            .then(([productData, categoryData, inventoryData]) => {
                setProducts(productData);
                setCategories(categoryData);
                setInventory(inventoryData);
            })
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    }, []);

    // ---------- stock helpers ----------
    const getStock = (productId) => inventory.find((i) => i.productId === productId);

    const availableQty = (productId) => getStock(productId)?.quantity ?? 0;

    // ---------- products shown on the left ----------
    const needle = search.trim().toLowerCase();

    const visibleProducts = products.filter((p) => {
        if (categoryId !== null && p.categoryId !== categoryId) return false;
        if (!needle) return true;
        return p.name.toLowerCase().includes(needle) || p.sku.toLowerCase().includes(needle);
    });

    // ---------- cart ----------
    const addToCart = (product) => {
        const available = availableQty(product.id);

        if (!getStock(product.id)) {
            setMessage({ type: "danger", text: `${product.name} has no stock record and cannot be sold.` });
            return;
        }
        if (available <= 0) {
            setMessage({ type: "danger", text: `${product.name} is out of stock.` });
            return;
        }

        const existing = cart.find((line) => line.product.id === product.id);

        if (existing) {
            if (existing.qty >= available) {
                setMessage({ type: "danger", text: `Only ${available} of ${product.name} in stock.` });
                return;
            }
            setCart(cart.map((line) =>
                line.product.id === product.id ? { ...line, qty: line.qty + 1 } : line
            ));
        } else {
            setCart([...cart, { product, qty: 1 }]);
        }
        setMessage(null);
    };

    const changeQty = (productId, newQty) => {
        const max = availableQty(productId);

        if (newQty > max) {
            setMessage({ type: "danger", text: `Only ${max} in stock.` });
            return;
        }
        if (newQty < 1) return;

        setCart(cart.map((line) =>
            line.product.id === productId ? { ...line, qty: newQty } : line
        ));
    };

    const removeFromCart = (productId) => {
        setCart(cart.filter((line) => line.product.id !== productId));
    };

    // ---------- totals (just an estimate, the backend gives the final amounts) ----------
    let subtotal = 0;
    let tax = 0;
    let units = 0;

    cart.forEach((line) => {
        const lineAmount = round2(line.product.sellingPrice * line.qty);
        subtotal += lineAmount;
        tax += round2((lineAmount * line.product.gstRate) / 100);
        units += line.qty;
    });

    subtotal = round2(subtotal);
    tax = round2(tax);
    const total = round2(subtotal + tax);

    // ---------- checkout ----------
    const handleCheckout = () => {
        const errors = {};

        if (customer.name.trim() && !/^[A-Za-z][A-Za-z ]{1,49}$/.test(customer.name.trim())) {
            errors.name = "Use 2-50 letters and spaces only.";
        }
        if (customer.phone && !/^[0-9]{10}$/.test(customer.phone)) {
            errors.phone = "Enter exactly 10 digits.";
        }
        if (customer.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(customer.email)) {
            errors.email = "Enter a valid email address.";
        }

        setCustomerErrors(errors);

        if (Object.keys(errors).length > 0) {
            setMessage({ type: "danger", text: "Please correct the customer details." });
            return;
        }
        if (cart.length === 0) {
            setMessage({ type: "danger", text: "Add at least one product to the cart." });
            return;
        }

        // open the payment popup with a fresh state
        setPaymentMethod("CASH");
        setPaymentIntent(null);
        setPaymentVerified(false);
        setOtp("");
        setShowPayment(true);
    };

    const chooseMethod = (method) => {
        setPaymentMethod(method);
        setPaymentIntent(null);
        setPaymentVerified(false);
        setOtp("");
    };

    // demo card payment: the backend makes an OTP, we type it back
    const handleStartCard = async () => {
        setBusy(true);
        try {
            setPaymentIntent(await startDemoPayment(total));
        } catch (err) {
            setMessage({ type: "danger", text: err.message });
        } finally {
            setBusy(false);
        }
    };

    const handleVerifyOtp = async () => {
        setBusy(true);
        try {
            await confirmDemoPayment(paymentIntent.reference, otp);
            setPaymentVerified(true);
        } catch (err) {
            setMessage({ type: "danger", text: err.message });
        } finally {
            setBusy(false);
        }
    };

    const handleCompleteSale = async () => {
        setBusy(true);
        try {
            const sale = await createSale({
                customerName: customer.name.trim() || undefined,
                customerPhone: customer.phone || undefined,
                customerEmail: customer.email || undefined,
                paymentMethod,
                paymentReference: paymentIntent?.reference,
                items: cart.map((line) => ({
                    productId: line.product.id,
                    quantity: line.qty,
                    unitPrice: line.product.sellingPrice,
                })),
            });

            // sale done: show receipt and clear everything
            setReceipt(sale);
            setCart([]);
            setCustomer({ name: "", phone: "", email: "" });
            setCustomerErrors({});
            setShowPayment(false);
            setMessage(null);
            loadStock();
        } catch (err) {
            setMessage({ type: "danger", text: err.message });
            setShowPayment(false);
            loadStock();
        } finally {
            setBusy(false);
        }
    };

    if (loading) {
        return <h4 className="text-center mt-5">Loading products...</h4>;
    }

    return (
        <>
            <h2 className="fw-bold mb-4">Point of Sale</h2>

            {error && <div className="alert alert-danger">{error}</div>}

            {message && (
                <div className={`alert alert-${message.type} d-flex justify-content-between`}>
                    {message.text}
                    <button className="btn-close" onClick={() => setMessage(null)}></button>
                </div>
            )}

            <div className="row">

                {/* ---------- Left: products ---------- */}
                <div className="col-lg-8 mb-4">

                    <input
                        className="form-control mb-3"
                        placeholder="Search by product name or SKU..."
                        value={search}
                        onChange={(e) => setSearch(e.target.value)}
                        autoFocus
                    />

                    <div className="d-flex flex-wrap gap-2 mb-3">
                        <button
                            className={`btn btn-sm ${categoryId === null ? "btn-primary" : "btn-outline-secondary"}`}
                            onClick={() => setCategoryId(null)}
                        >
                            All
                        </button>
                        {categories.map((c) => (
                            <button
                                key={c.id}
                                className={`btn btn-sm ${categoryId === c.id ? "btn-primary" : "btn-outline-secondary"}`}
                                onClick={() => setCategoryId(c.id)}
                            >
                                {c.name}
                            </button>
                        ))}
                    </div>

                    {visibleProducts.length === 0 && (
                        <p className="text-center text-secondary">No products match your search.</p>
                    )}

                    <div className="row">
                        {visibleProducts.map((product) => {
                            const stock = getStock(product.id);
                            const status = stock ? stockStatus(stock.quantity, stock.reorderLevel) : "OUT";
                            const soldOut = !stock || stock.quantity <= 0;
                            const inCart = cart.find((line) => line.product.id === product.id);

                            return (
                                <div className="col-6 col-md-4 mb-3" key={product.id}>
                                    <div
                                        className={`card h-100 shadow-sm product-tile ${soldOut ? "disabled" : ""} ${inCart ? "border-primary" : "border-0"}`}
                                        onClick={() => !soldOut && addToCart(product)}
                                    >
                                        <div className="card-body">
                                            <small className="text-secondary">{product.sku}</small>
                                            <h6 className="fw-bold">{product.name}</h6>
                                            <h5 className="text-primary mb-0">{formatMoney(product.sellingPrice)}</h5>
                                            <small className="text-secondary">+ {product.gstRate}% GST</small>

                                            <div className="mt-2">
                                                {!stock && <span className="badge bg-secondary">No stock record</span>}
                                                {stock && status === "OUT" && <span className="badge bg-danger">Out of stock</span>}
                                                {stock && status === "LOW" && <span className="badge bg-warning text-dark">Only {stock.quantity} left</span>}
                                                {stock && status === "OK" && <span className="badge bg-success">{stock.quantity} available</span>}
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            );
                        })}
                    </div>

                </div>

                {/* ---------- Right: cart ---------- */}
                <div className="col-lg-4">
                    <div className="card border-0 shadow-sm">
                        <div className="card-body">

                            <div className="d-flex justify-content-between align-items-center mb-3">
                                <h5 className="fw-bold mb-0">
                                    Cart <span className="badge bg-primary">{units}</span>
                                </h5>
                                {cart.length > 0 && (
                                    <button className="btn btn-link text-secondary p-0" onClick={() => setCart([])}>
                                        Clear
                                    </button>
                                )}
                            </div>

                            {/* Customer */}
                            <h6 className="fw-bold">Customer details</h6>

                            <input
                                className={`form-control mb-1 ${customerErrors.name ? "is-invalid" : ""}`}
                                placeholder="Name"
                                maxLength={50}
                                value={customer.name}
                                onChange={(e) => setCustomer({ ...customer, name: e.target.value })}
                            />
                            {customerErrors.name && <small className="text-danger">{customerErrors.name}</small>}

                            <input
                                className={`form-control mt-2 mb-1 ${customerErrors.phone ? "is-invalid" : ""}`}
                                placeholder="10-digit phone "
                                maxLength={10}
                                value={customer.phone}
                                onChange={(e) => setCustomer({ ...customer, phone: e.target.value.replace(/\D/g, "") })}
                            />
                            {customerErrors.phone && <small className="text-danger">{customerErrors.phone}</small>}

                            <input
                                className={`form-control mt-2 mb-1 ${customerErrors.email ? "is-invalid" : ""}`}
                                placeholder="Email (optional)"
                                value={customer.email}
                                onChange={(e) => setCustomer({ ...customer, email: e.target.value })}
                            />
                            {customerErrors.email && <small className="text-danger">{customerErrors.email}</small>}

                            <hr />

                            {/* Cart items */}
                            {cart.length === 0 ? (
                                <p className="text-center text-secondary my-4">Cart is empty. Click a product to add it.</p>
                            ) : (
                                cart.map((line) => (
                                    <div className="mb-3" key={line.product.id}>
                                        <div className="d-flex justify-content-between">
                                            <strong>{line.product.name}</strong>
                                            <button
                                                className="btn btn-sm btn-outline-danger"
                                                onClick={() => removeFromCart(line.product.id)}
                                            >
                                                ×
                                            </button>
                                        </div>

                                        <div className="d-flex justify-content-between align-items-center mt-1">
                                            <div className="d-flex align-items-center gap-2">
                                                <button
                                                    className="btn btn-outline-secondary btn-sm"
                                                    disabled={line.qty <= 1}
                                                    onClick={() => changeQty(line.product.id, line.qty - 1)}
                                                >
                                                    -
                                                </button>
                                                <span className="fw-bold">{line.qty}</span>
                                                <button
                                                    className="btn btn-outline-secondary btn-sm"
                                                    disabled={line.qty >= availableQty(line.product.id)}
                                                    onClick={() => changeQty(line.product.id, line.qty + 1)}
                                                >
                                                    +
                                                </button>
                                            </div>
                                            <span>{formatMoney(line.product.sellingPrice * line.qty)}</span>
                                        </div>

                                        <small className="text-secondary">
                                            {formatMoney(line.product.sellingPrice)} each · GST {line.product.gstRate}%
                                        </small>
                                    </div>
                                ))
                            )}

                            <hr />

                            {/* Totals */}
                            <div className="d-flex justify-content-between">
                                <span>Subtotal</span>
                                <span>{formatMoney(subtotal)}</span>
                            </div>
                            <div className="d-flex justify-content-between">
                                <span>GST</span>
                                <span>{formatMoney(tax)}</span>
                            </div>
                            <div className="d-flex justify-content-between fs-5 fw-bold">
                                <span>Total</span>
                                <span className="text-primary">{formatMoney(total)}</span>
                            </div>
                            <small className="text-secondary">Estimate. The server calculates the final amount.</small>

                            <button
                                className="btn btn-primary w-100 mt-3"
                                disabled={cart.length === 0}
                                onClick={handleCheckout}
                            >
                                Proceed to Payment
                            </button>

                        </div>
                    </div>
                </div>

            </div>

            {/* ---------- Payment popup ---------- */}
            <Modal
                open={showPayment}
                onClose={() => !busy && setShowPayment(false)}
                title="Payment"
                footer={
                    <>
                        <button className="btn btn-outline-secondary" onClick={() => setShowPayment(false)} disabled={busy}>
                            Cancel
                        </button>

                        {paymentMethod === "CASH" && (
                            <button className="btn btn-primary" onClick={handleCompleteSale} disabled={busy}>
                                Complete cash sale
                            </button>
                        )}

                        {paymentMethod === "CARD" && !paymentVerified && (
                            <button
                                className="btn btn-primary"
                                onClick={handleVerifyOtp}
                                disabled={busy || !paymentIntent || otp.length !== 6}
                            >
                                Verify OTP
                            </button>
                        )}

                        {paymentMethod === "CARD" && paymentVerified && (
                            <button className="btn btn-primary" onClick={handleCompleteSale} disabled={busy}>
                                Complete sale
                            </button>
                        )}
                    </>
                }
            >
                <div className="d-flex justify-content-between bg-light rounded p-3 mb-3">
                    <span>Amount due</span>
                    <strong className="fs-5 text-primary">{formatMoney(total)}</strong>
                </div>

                <div className="btn-group w-100 mb-3">
                    <button
                        className={`btn ${paymentMethod === "CASH" ? "btn-primary" : "btn-outline-secondary"}`}
                        onClick={() => chooseMethod("CASH")}
                    >
                        Cash
                    </button>
                    <button
                        className={`btn ${paymentMethod === "CARD" ? "btn-primary" : "btn-outline-secondary"}`}
                        onClick={() => chooseMethod("CARD")}
                    >
                        Card (demo)
                    </button>
                </div>

                {paymentMethod === "CASH" && (
                    <p className="text-secondary mb-0">Record this bill as paid in cash.</p>
                )}

                {paymentMethod === "CARD" && (
                    <>
                        {!paymentIntent ? (
                            <button className="btn btn-outline-secondary w-100" onClick={handleStartCard} disabled={busy}>
                                Generate demo OTP
                            </button>
                        ) : (
                            <>
                                <div className="alert alert-warning">
                                    <strong>Test OTP: {paymentIntent.demoOtp}</strong>
                                </div>

                                <label className="form-label">Enter the 6-digit OTP</label>
                                <input
                                    className="form-control"
                                    maxLength={6}
                                    value={otp}
                                    onChange={(e) => setOtp(e.target.value.replace(/\D/g, ""))}
                                />

                                {paymentVerified && (
                                    <span className="badge bg-success mt-2">Demo card verified</span>
                                )}
                            </>
                        )}

                        <small className="text-secondary d-block mt-3">
                            DEMO ONLY. No bank is contacted and no money is taken.
                        </small>
                    </>
                )}
            </Modal>

            {/* ---------- Receipt popup ---------- */}
            <Modal
                open={!!receipt}
                onClose={() => setReceipt(null)}
                title="Sale completed"
                footer={
                    <button className="btn btn-primary" onClick={() => setReceipt(null)}>
                        New sale
                    </button>
                }
            >
                {receipt && <Receipt sale={receipt} />}
            </Modal>
        </>
    );
}

export default POS;
