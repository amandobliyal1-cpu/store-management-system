
import { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import {
    getReturns,
    getMyReturns,
    getReturnableItems,
    createReturn,
} from "../services/api";
import { formatDate, formatMoney } from "../utils/format";
import DataTable from "../Component/DataTable";
import Modal from "../Component/Modal";

function Returns() {
    const { user } = useAuth();
    const isAdmin = user.role === "ADMIN";

    // Return history
    const [history, setHistory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState(null);

    // Start a return form
    const [invoiceNumber, setInvoiceNumber] = useState("");
    const [invoiceItems, setInvoiceItems] = useState([]);
    const [quantities, setQuantities] = useState({});
    const [reason, setReason] = useState("");
    const [description, setDescription] = useState("");
    const [busy, setBusy] = useState(false);

    // Return details popup
    const [viewing, setViewing] = useState(null);

    const loadHistory = () => {
        const request = isAdmin ? getReturns() : getMyReturns();

        request
            .then((data) => setHistory([...data].sort((a, b) => b.id - a.id)))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        loadHistory();
    }, []);

    // Find original invoice
    const handleFindInvoice = async (e) => {
        e.preventDefault();

        setBusy(true);
        setMessage(null);
        setInvoiceItems([]);
        setQuantities({});
        setReason("");
        setDescription("");

        try {
            setInvoiceItems(await getReturnableItems(invoiceNumber.trim()));
        } catch (err) {
            setMessage({ type: "danger", text: err.message });
        } finally {
            setBusy(false);
        }
    };

    // Process return immediately
    const handleSubmit = async () => {
        const items = [];

        for (const item of invoiceItems) {
            const qty = Number(quantities[item.saleItemId] || 0);

            if (!Number.isInteger(qty) || qty < 0 || qty > item.remainingQuantity) {
                setMessage({
                    type: "danger",
                    text: `${item.productName}: enter a quantity from 0 to ${item.remainingQuantity}.`,
                });
                return;
            }

            if (qty > 0) {
                items.push({
                    saleItemId: item.saleItemId,
                    quantity: qty,
                });
            }
        }

        if (items.length === 0) {
            setMessage({
                type: "danger",
                text: "Enter a return quantity for at least one product.",
            });
            return;
        }

        if (!reason) {
            setMessage({
                type: "danger",
                text: "Select a return reason.",
            });
            return;
        }

        setBusy(true);

        try {
            const result = await createReturn({
                saleId: invoiceItems[0].saleId,
                returnReason: reason,
                returnDescription: description.trim() || null,
                items,
            });

            setMessage({
                type: "success",
                text: `Return #${result.id} completed. Refund ${formatMoney(result.totalRefund)}.`,
            });

            setInvoiceItems([]);
            setInvoiceNumber("");
            setQuantities({});
            setReason("");
            setDescription("");

            loadHistory();
        } catch (err) {
            setMessage({ type: "danger", text: err.message });
        } finally {
            setBusy(false);
        }
    };

    const columns = [
        {
            header: "Return #",
            text: (r) => r.id,
            render: (r) => <strong>#{r.id}</strong>,
        },
        {
            header: "Invoice",
            text: (r) => r.invoiceNumber,
        },
        {
            header: "Date",
            text: (r) => formatDate(r.returnDate),
        },
        {
            header: "Status",
            text: (r) => r.status,
            render: (r) => (
                <span className="badge bg-success">
                    COMPLETED
                </span>
            ),
        },
        {
            header: "Items",
            text: (r) => r.items.reduce((sum, i) => sum + i.quantity, 0),
            right: true,
        },
        {
            header: "Refund",
            text: (r) => r.totalRefund,
            right: true,
            render: (r) => (
                <span className="text-primary">
                    {formatMoney(r.totalRefund)}
                </span>
            ),
        },
    ];

    const estimatedRefund = invoiceItems.reduce(
        (sum, i) =>
            sum +
            Number(quantities[i.saleItemId] || 0) *
                i.unitPrice *
                (1 + i.gstRate / 100),
        0
    );

    return (
        <>
            <h2 className="fw-bold mb-4">Returns</h2>

            {message && (
                <div className={`alert alert-${message.type} d-flex justify-content-between`}>
                    {message.text}
                    <button
                        className="btn-close"
                        onClick={() => setMessage(null)}
                    />
                </div>
            )}

            {/* Start a return */}
            <div className="card border-0 shadow-sm mb-4">
                <div className="card-body">
                    <h5 className="fw-bold mb-3">Start a return</h5>

                    <form
                        className="d-flex gap-2"
                        onSubmit={handleFindInvoice}
                        style={{ maxWidth: "420px" }}
                    >
                        <input
                            className="form-control"
                            placeholder="Invoice number, e.g. INV-2026-001"
                            value={invoiceNumber}
                            onChange={(e) => setInvoiceNumber(e.target.value)}
                        />

                        <button
                            className="btn btn-primary"
                            disabled={!invoiceNumber.trim() || busy}
                        >
                            Find
                        </button>
                    </form>

                    {invoiceItems.length > 0 && (
                        <div className="mt-4">
                            <p>
                                <strong>{invoiceItems[0].invoiceNumber}</strong>
                                {" · "}
                                {formatDate(invoiceItems[0].saleDate)}
                                {" · "}
                                {invoiceItems[0].customerName ?? "Walk-in"}
                            </p>

                            <div className="table-responsive">
                                <table className="table align-middle">
                                    <thead>
                                        <tr>
                                            <th>Product</th>
                                            <th className="text-end">Price</th>
                                            <th className="text-end">Sold</th>
                                            <th className="text-end">Returnable</th>
                                            <th style={{ width: "140px" }}>Return qty</th>
                                        </tr>
                                    </thead>

                                    <tbody>
                                        {invoiceItems.map((item) => (
                                            <tr key={item.saleItemId}>
                                                <td>
                                                    <strong>{item.productName}</strong>
                                                    {" · "}
                                                    {item.sku}
                                                </td>

                                                <td className="text-end">
                                                    {formatMoney(item.unitPrice)}
                                                </td>

                                                <td className="text-end">
                                                    {item.soldQuantity}
                                                </td>

                                                <td className="text-end">
                                                    {item.remainingQuantity}
                                                </td>

                                                <td>
                                                    <input
                                                        type="number"
                                                        min="0"
                                                        max={item.remainingQuantity}
                                                        className="form-control"
                                                        placeholder="0"
                                                        disabled={item.remainingQuantity === 0}
                                                        value={quantities[item.saleItemId] ?? ""}
                                                        onChange={(e) =>
                                                            setQuantities({
                                                                ...quantities,
                                                                [item.saleItemId]: e.target.value,
                                                            })
                                                        }
                                                    />
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>

                            <div className="row align-items-end">
                                <div className="col-md-4 mb-3">
                                    <label className="form-label mb-1">
                                        Return reason
                                    </label>

                                    <select
                                        className="form-select"
                                        value={reason}
                                        onChange={(e) => setReason(e.target.value)}
                                    >
                                        <option value="">Select...</option>
                                        {["Defective", "Damaged", "Wrong item", "Other"].map((r) => (
                                            <option key={r} value={r}>
                                                {r}
                                            </option>
                                        ))}
                                    </select>
                                </div>

                                <div className="col-md-8 mb-3">
                                    <label className="form-label mb-1">
                                        Description (optional)
                                    </label>

                                    <textarea
                                        className="form-control"
                                        rows="2"
                                        maxLength="500"
                                        placeholder="Add additional details about the return..."
                                        value={description}
                                        onChange={(e) => setDescription(e.target.value)}
                                    />

                                    <small className="text-secondary">
                                        Optional · Maximum 500 characters
                                    </small>
                                </div>
                            </div>

                            <div className="row align-items-end">
                                <div className="col-md-8 mb-3">
                                    <small className="text-secondary">
                                        Estimated refund
                                    </small>
                                    <div className="fw-bold text-primary">
                                        {formatMoney(estimatedRefund)}
                                    </div>
                                </div>

                                <div className="col-md-4 mb-3">
                                    <button
                                        type="button"
                                        className="btn btn-primary w-100"
                                        onClick={handleSubmit}
                                        disabled={busy}
                                    >
                                        {busy ? "Processing..." : "Process return"}
                                    </button>
                                </div>
                            </div>
                        </div>
                    )}
                </div>
            </div>

            {/* Return history */}
            <h5 className="fw-bold mb-3">Return history</h5>

            <DataTable
                rows={history}
                columns={columns}
                rowKey={(r) => r.id}
                loading={loading}
                error={error}
                searchPlaceholder="Search by return # or invoice..."
                emptyText="No returns recorded."
                onRowClick={setViewing}
            />

            {/* Return details */}
            <Modal
                open={!!viewing}
                onClose={() => setViewing(null)}
                title={`Return #${viewing?.id ?? ""}`}
            >
                {viewing && (
                    <>
                        <p className="text-secondary">
                            Against {viewing.invoiceNumber}
                            {" · "}
                            {formatDate(viewing.returnDate)}
                        </p>

                        <div className="mb-3">
                            <div>
                                <strong>Reason:</strong>{" "}
                                {viewing.returnReason ?? "—"}
                            </div>

                            <div>
                                <strong>Status:</strong>{" "}
                                <span className="badge bg-success">COMPLETED</span>
                            </div>

                            {viewing.returnDescription && (
                                <div className="mt-2">
                                    <strong>Description:</strong>
                                    <p className="mb-0 text-secondary">
                                        {viewing.returnDescription}
                                    </p>
                                </div>
                            )}
                        </div>

                        <ul className="list-group mb-3">
                            {viewing.items.map((item) => (
                                <li
                                    className="list-group-item d-flex justify-content-between"
                                    key={item.id}
                                >
                                    <span>
                                        {item.productName} × {item.quantity}
                                    </span>

                                    <span>
                                        {formatMoney(item.subtotal + item.taxAmount)}
                                    </span>
                                </li>
                            ))}
                        </ul>

                        <div className="text-end">
                            <div>
                                Subtotal {formatMoney(viewing.subtotal)}
                            </div>
                            <div>
                                GST refunded {formatMoney(viewing.taxAmount)}
                            </div>
                            <div className="fw-bold fs-5">
                                Total refund {formatMoney(viewing.totalRefund)}
                            </div>
                        </div>
                    </>
                )}
            </Modal>
        </>
    );
}

export default Returns;
