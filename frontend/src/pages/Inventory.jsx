
import { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import {
    getInventory,
    getProducts,
    createStockRecord,
    stockIn,
    stockOut
} from "../services/api";
import { stockStatus } from "../utils/format";
import DataTable from "../Component/DataTable";
import Modal from "../Component/Modal";

function Inventory() {

    const { user } = useAuth();
    const isAdmin = user.role === "ADMIN";

    const [inventory, setInventory] = useState([]);
    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [filter, setFilter] = useState("ALL");

    // stock in / out popup
    const [stockItem, setStockItem] = useState(null);
    const [stockType, setStockType] = useState("in");
    const [quantity, setQuantity] = useState("");

    // create stock record popup
    const [showCreate, setShowCreate] = useState(false);
    const [newRecord, setNewRecord] = useState({
        productId: "",
        quantity: "0",
        reorderLevel: "10"
    });

    const [popupError, setPopupError] = useState("");
    const [saving, setSaving] = useState(false);

    const loadData = async () => {
        try {
            setError("");

            const inventoryData = await getInventory();
            setInventory(inventoryData);

            if (isAdmin) {
                setProducts(await getProducts());
            }
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadData();
    }, []);

    // inventory statistics
    const lowCount = inventory.filter(
        (i) => stockStatus(i.quantity, i.reorderLevel) === "LOW"
    ).length;

    const outCount = inventory.filter(
        (i) => i.quantity <= 0
    ).length;

    const totalUnits = inventory.reduce(
        (sum, i) => sum + i.quantity,
        0
    );

    // products without stock records
    const trackedIds = inventory.map((i) => i.productId);
    const untracked = products.filter(
        (p) => !trackedIds.includes(p.id)
    );

    // filter inventory records
    const visibleRows = inventory.filter((item) => {

        if (filter === "LOW") {
            return stockStatus(item.quantity, item.reorderLevel) === "LOW";
        }

        if (filter === "OUT") {
            return item.quantity <= 0;
        }

        return true;
    });

    // ---------- stock in / out ----------
    const openStock = (item, type) => {
        setStockItem(item);
        setStockType(type);
        setQuantity("");
        setPopupError("");
    };

    const handleStock = async () => {
        const qty = Number(quantity);

        if (!Number.isInteger(qty) || qty <= 0) {
            setPopupError("Enter a whole number greater than zero.");
            return;
        }

        setSaving(true);

        try {
            if (stockType === "in") {
                await stockIn(stockItem.productId, qty);
            } else {
                await stockOut(stockItem.productId, qty);
            }

            setStockItem(null);
            loadData();

        } catch (err) {
            setPopupError(err.message);
        } finally {
            setSaving(false);
        }
    };

    // ---------- create stock record ----------
    const handleCreate = async () => {

        if (!newRecord.productId) {
            setPopupError("Select a product.");
            return;
        }

        setSaving(true);

        try {
            await createStockRecord(Number(newRecord.productId), {
                quantity: Number(newRecord.quantity),
                reorderLevel: Number(newRecord.reorderLevel)
            });

            setShowCreate(false);
            setNewRecord({
                productId: "",
                quantity: "0",
                reorderLevel: "10"
            });

            loadData();

        } catch (err) {
            setPopupError(err.message);
        } finally {
            setSaving(false);
        }
    };

    // ---------- table columns ----------
    const columns = [
        {
            header: "SKU",
            text: (i) => i.sku
        },
        {
            header: "Product",
            text: (i) => i.productName,
            render: (i) => <strong>{i.productName}</strong>
        },
        {
            header: "Available",
            text: (i) => i.quantity,
            right: true
        },
        {
            header: "Reorder level",
            text: (i) => i.reorderLevel,
            right: true
        },
        {
            header: "Status",
            render: (i) => {
                const status = stockStatus(i.quantity, i.reorderLevel);

                if (status === "OUT") {
                    return (
                        <span className="badge bg-danger">
                            Out of stock
                        </span>
                    );
                }

                if (status === "LOW") {
                    return (
                        <span className="badge bg-warning text-dark">
                            Low stock
                        </span>
                    );
                }

                return (
                    <span className="badge bg-success">
                        Available
                    </span>
                );
            }
        }
    ];

    // only admins can change stock
    if (isAdmin) {
        columns.push({
            header: "",
            right: true,
            render: (i) => (
                <div className="d-flex gap-2 justify-content-end">
                    <button
                        className="btn btn-outline-secondary btn-sm"
                        onClick={() => openStock(i, "in")}
                    >
                        Stock in
                    </button>

                    <button
                        className="btn btn-outline-danger btn-sm"
                        onClick={() => openStock(i, "out")}
                    >
                        Stock out
                    </button>
                </div>
            )
        });
    }

    // ---------- filter buttons ----------
    const filterButtons = (
        <div className="btn-group">
            {[
                { value: "ALL", label: "All" },
                { value: "LOW", label: "Low Stock" },
                { value: "OUT", label: "Out of Stock" }
            ].map((f) => (
                <button
                    key={f.value}
                    className={`btn ${
                        filter === f.value
                            ? "btn-primary"
                            : "btn-outline-secondary"
                    }`}
                    onClick={() => setFilter(f.value)}
                >
                    {f.label}
                </button>
            ))}
        </div>
    );

    return (
        <>
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2 className="fw-bold mb-0">Inventory</h2>

                {isAdmin && untracked.length > 0 && (
                    <button
                        className="btn btn-primary"
                        onClick={() => {
                            setShowCreate(true);
                            setPopupError("");
                        }}
                    >
                        Create stock record ({untracked.length})
                    </button>
                )}
            </div>

            {/* Inventory statistics */}
            <div className="row mb-2">
                {[
                    {
                        label: "Tracked products",
                        value: inventory.length
                    },
                    {
                        label: "Units on hand",
                        value: totalUnits
                    },
                    {
                        label: "Low stock",
                        value: lowCount
                    },
                    {
                        label: "Out of stock",
                        value: outCount,
                        danger: outCount > 0
                    }
                ].map((box) => (
                    <div className="col-6 col-lg-3 mb-4" key={box.label}>
                        <div className="card border-0 shadow-sm">
                            <div className="card-body">
                                <p className="text-secondary mb-1">
                                    {box.label}
                                </p>

                                <h4 className={`fw-bold ${box.danger ? "text-danger" : ""}`}>
                                    {box.value}
                                </h4>
                            </div>
                        </div>
                    </div>
                ))}
            </div>

            {/* Inventory table */}
            <DataTable
                rows={visibleRows}
                columns={columns}
                rowKey={(i) => i.id}
                loading={loading}
                error={error}
                searchPlaceholder="Search product or SKU..."
                emptyText="No inventory records."
                toolbar={filterButtons}
            />

            {/* Stock in / out modal */}
            <Modal
                open={!!stockItem}
                onClose={() => setStockItem(null)}
                title={`${stockType === "in" ? "Stock in" : "Stock out"} · ${stockItem?.productName ?? ""}`}
                footer={
                    <>
                        <button
                            className="btn btn-outline-secondary"
                            onClick={() => setStockItem(null)}
                        >
                            Cancel
                        </button>

                        <button
                            className={`btn ${stockType === "in" ? "btn-primary" : "btn-danger"}`}
                            onClick={handleStock}
                            disabled={saving}
                        >
                            {stockType === "in" ? "Add stock" : "Remove stock"}
                        </button>
                    </>
                }
            >
                {popupError && (
                    <div className="alert alert-danger">
                        {popupError}
                    </div>
                )}

                <p className="text-secondary">
                    Currently <strong>{stockItem?.quantity}</strong> units on hand.
                </p>

                <label className="form-label">Quantity</label>

                <input
                    type="number"
                    min="1"
                    className="form-control"
                    value={quantity}
                    onChange={(e) => setQuantity(e.target.value)}
                    autoFocus
                />
            </Modal>

            {/* Create stock record modal */}
            <Modal
                open={showCreate}
                onClose={() => setShowCreate(false)}
                title="Create stock record"
                footer={
                    <>
                        <button
                            className="btn btn-outline-secondary"
                            onClick={() => setShowCreate(false)}
                        >
                            Cancel
                        </button>

                        <button
                            className="btn btn-primary"
                            onClick={handleCreate}
                            disabled={saving}
                        >
                            Create
                        </button>
                    </>
                }
            >
                {popupError && (
                    <div className="alert alert-danger">
                        {popupError}
                    </div>
                )}

                <div className="mb-3">
                    <label className="form-label">
                        Product (without a stock record)
                    </label>

                    <select
                        className="form-select"
                        value={newRecord.productId}
                        onChange={(e) =>
                            setNewRecord({
                                ...newRecord,
                                productId: e.target.value
                            })
                        }
                    >
                        <option value="">Select...</option>

                        {untracked.map((p) => (
                            <option key={p.id} value={p.id}>
                                {p.name} ({p.sku})
                            </option>
                        ))}
                    </select>
                </div>

                <div className="mb-3">
                    <label className="form-label">Opening quantity</label>

                    <input
                        type="number"
                        min="0"
                        className="form-control"
                        value={newRecord.quantity}
                        onChange={(e) =>
                            setNewRecord({
                                ...newRecord,
                                quantity: e.target.value
                            })
                        }
                    />
                </div>

                <div className="mb-3">
                    <label className="form-label">Reorder level</label>

                    <input
                        type="number"
                        min="0"
                        className="form-control"
                        value={newRecord.reorderLevel}
                        onChange={(e) =>
                            setNewRecord({
                                ...newRecord,
                                reorderLevel: e.target.value
                            })
                        }
                    />
                </div>
            </Modal>
        </>
    );
}

export default Inventory;
