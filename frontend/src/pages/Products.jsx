import { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import {
    getProducts,
    getCategories,
    getInventory,
    createProduct,
    updateProduct,
    deleteProduct,
    createCategory,
    deleteCategory,
    createStockRecord,
} from "../services/api";
import { formatMoney } from "../utils/format";
import DataTable from "../Component/DataTable";
import Modal from "../Component/Modal";
import StockBadge from "../Component/StockBadge";

const emptyForm = {
    name: "",
    description: "",
    categoryId: "",
    costPrice: "",
    sellingPrice: "",
    gstRate: "18",
    initialStock: "0",
    reorderLevel: "10",
};

function Products() {

    const { user } = useAuth();
    const isAdmin = user.role === "ADMIN";

    const [products, setProducts] = useState([]);
    const [categories, setCategories] = useState([]);
    const [inventory, setInventory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState(null); // { type, text }

    const [categoryFilter, setCategoryFilter] = useState(null);

    // popups
    const [viewing, setViewing] = useState(null);
    const [deleting, setDeleting] = useState(null);

    // add / edit product popup
    const [showForm, setShowForm] = useState(false);
    const [editing, setEditing] = useState(null); // null = adding a new product
    const [form, setForm] = useState(emptyForm);
    const [formError, setFormError] = useState("");

    // add category popup
    const [showCategory, setShowCategory] = useState(false);
    const [categoryName, setCategoryName] = useState("");

    const [deletingCategory, setDeletingCategory] = useState(null);

    const [saving, setSaving] = useState(false);

    const loadData = async () => {
        try {
            const [productData, categoryData, inventoryData] = await Promise.all([
                getProducts(),
                getCategories(),
                getInventory(),
            ]);
            setProducts(productData);
            setCategories(categoryData);
            setInventory(inventoryData);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadData();
    }, []);

    // find the stock record of a product
    const getStock = (productId) => inventory.find((i) => i.productId === productId);

    const visibleProducts = products.filter(
        (p) => categoryFilter === null || p.categoryId === categoryFilter
    );

    // ---------- add / edit ----------
    const openAdd = () => {
        setEditing(null);
        setForm(emptyForm);
        setFormError("");
        setShowForm(true);
    };

    const openEdit = (product) => {
        setEditing(product);
        setForm({
            ...emptyForm,
            name: product.name,
            description: product.description ?? "",
            categoryId: String(product.categoryId ?? ""),
            costPrice: String(product.costPrice),
            sellingPrice: String(product.sellingPrice),
            gstRate: String(product.gstRate),
        });
        setFormError("");
        setShowForm(true);
    };

    const handleSave = async (e) => {
        e.preventDefault();

        // simple checks
        if (!form.name.trim()) return setFormError("Product name is required.");
        if (!form.categoryId) return setFormError("Select a category.");
        if (!(Number(form.costPrice) > 0)) return setFormError("Cost price must be more than 0.");
        if (!(Number(form.sellingPrice) > 0)) return setFormError("Selling price must be more than 0.");
        if (form.gstRate === "" || Number(form.gstRate) < 0 || Number(form.gstRate) > 100) {
            return setFormError("GST must be between 0 and 100.");
        }

        const body = {
            name: form.name.trim(),
            description: form.description || undefined,
            categoryId: Number(form.categoryId),
            costPrice: Number(form.costPrice),
            sellingPrice: Number(form.sellingPrice),
            gstRate: Number(form.gstRate),
        };

        setSaving(true);
        try {
            if (editing) {
                await updateProduct(editing.id, body);
                setMessage({ type: "success", text: "Product updated." });
            } else {
                const created = await createProduct(body);

                // a product needs a stock record before it can be sold
                try {
                    await createStockRecord(created.id, {
                        quantity: Number(form.initialStock) || 0,
                        reorderLevel: Number(form.reorderLevel) || 0,
                    });
                    setMessage({ type: "success", text: "Product created." });
                } catch (err) {
                    setMessage({
                        type: "warning",
                        text: `Product created, but the stock record failed: ${err.message}. Add it from Inventory.`,
                    });
                }
            }
            setShowForm(false);
            loadData();
        } catch (err) {
            setFormError(err.message);
        } finally {
            setSaving(false);
        }
    };

    // ---------- delete ----------
    const handleDelete = async () => {
        setSaving(true);
        try {
            await deleteProduct(deleting.id);
            setMessage({ type: "success", text: `Deleted "${deleting.name}".` });
            setDeleting(null);
            loadData();
        } catch (err) {
            setMessage({
                type: "danger",
                text: "Could not delete this product. Products that are part of past sales must be kept.",
            });
            setDeleting(null);
        } finally {
            setSaving(false);
        }
    };

    // ---------- category ----------
    const handleAddCategory = async (e) => {
        e.preventDefault();

        if (!categoryName.trim()) return;

        setSaving(true);
        try {
            await createCategory({ name: categoryName.trim() });
            setMessage({ type: "success", text: `Category "${categoryName.trim()}" added.` });
            setCategoryName("");
            setShowCategory(false);
            loadData();
        } catch (err) {
            setMessage({ type: "danger", text: err.message });
        } finally {
            setSaving(false);
        }
    };

    const handleDeleteCategory = async () => {
        setSaving(true);
        try {
            await deleteCategory(deletingCategory.id);
            setMessage({ type: "success", text: `Category "${deletingCategory.name}" deleted.` });
            setCategoryFilter(null);
            loadData();
        } catch (err) {
            setMessage({ type: "danger", text: err.message });
        } finally {
            setDeletingCategory(null);
            setSaving(false);
        }
    };

    const columns = [
        { header: "ID", text: (p) => p.id },
        { header: "SKU", text: (p) => p.sku },
        { header: "Product", text: (p) => p.name, render: (p) => <strong>{p.name}</strong> },
        { header: "Category", text: (p) => p.categoryName ?? "", render: (p) => p.categoryName ?? "—" },
        { header: "Price", text: (p) => p.sellingPrice, right: true, render: (p) => <span className="text-primary">{formatMoney(p.sellingPrice)}</span> },
        { header: "GST", text: (p) => p.gstRate, right: true, render: (p) => `${p.gstRate}%` },
        { header: "Stock", render: (p) => <StockBadge inv={getStock(p.id)} /> },
    ];

    if (isAdmin) {
        columns.push({
            header: "",
            right: true,
            render: (p) => (
                <div className="d-flex gap-2 justify-content-end">
                    <button className="btn btn-outline-secondary btn-sm" onClick={(e) => { e.stopPropagation(); openEdit(p); }}>
                        Edit
                    </button>
                    <button className="btn btn-outline-danger btn-sm" onClick={(e) => { e.stopPropagation(); setDeleting(p); }}>
                        Delete
                    </button>
                </div>
            ),
        });
    }

    return (
        <>
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2 className="fw-bold mb-0">Products</h2>

                {isAdmin && (
                    <div className="d-flex gap-2">
                        <button className="btn btn-outline-secondary" onClick={() => setShowCategory(true)}>
                            Add Category
                        </button>
                        <button className="btn btn-primary" onClick={openAdd}>
                            Add Product
                        </button>
                    </div>
                )}
            </div>

            {message && (
                <div className={`alert alert-${message.type} d-flex justify-content-between`}>
                    {message.text}
                    <button className="btn-close" onClick={() => setMessage(null)}></button>
                </div>
            )}

            {/* Category filter buttons */}
            <div className="d-flex flex-wrap gap-2 mb-3">
                <button
                    className={`btn btn-sm ${categoryFilter === null ? "btn-primary" : "btn-outline-secondary"}`}
                    onClick={() => setCategoryFilter(null)}
                >
                    All
                </button>
                {categories.map((c) => (
                    <button
                        key={c.id}
                        className={`btn btn-sm ${categoryFilter === c.id ? "btn-primary" : "btn-outline-secondary"}`}
                        onClick={() => setCategoryFilter(c.id)}
                    >
                        {c.name}
                    </button>
                ))}

                {/* admin: delete the selected category */}
                {isAdmin && categoryFilter !== null && (
                    <button
                        className="btn btn-sm btn-outline-danger ms-auto"
                        onClick={() => setDeletingCategory(categories.find((c) => c.id === categoryFilter))}
                    >
                        Delete category
                    </button>
                )}
            </div>

            <DataTable
                rows={visibleProducts}
                columns={columns}
                rowKey={(p) => p.id}
                loading={loading}
                error={error}
                searchPlaceholder="Search name, ID, SKU or category..."
                emptyText="No products here yet."
                onRowClick={setViewing}
            />

            {/* Product details */}
            <Modal open={!!viewing} onClose={() => setViewing(null)} title={viewing?.name ?? ""}>
                {viewing && (
                    <>
                        <p className="mb-1"><strong>Product ID:</strong> {viewing.id}</p>
                        <p className="mb-1"><strong>SKU:</strong> {viewing.sku}</p>
                        <p className="mb-1"><strong>Category:</strong> {viewing.categoryName ?? "—"}</p>
                        <p className="mb-1"><strong>Description:</strong> {viewing.description || "—"}</p>
                        <p className="mb-1"><strong>Selling price:</strong> {formatMoney(viewing.sellingPrice)}</p>
                        {isAdmin && <p className="mb-1"><strong>Cost price:</strong> {formatMoney(viewing.costPrice)}</p>}
                        <p className="mb-1"><strong>GST:</strong> {viewing.gstRate}%</p>
                        <p className="mb-0"><strong>Stock:</strong> <StockBadge inv={getStock(viewing.id)} /></p>
                    </>
                )}
            </Modal>

            {/* Add / edit product */}
            <Modal
                open={showForm}
                onClose={() => setShowForm(false)}
                title={editing ? "Edit product" : "Add product"}
                large
                footer={
                    <>
                        <button className="btn btn-outline-secondary" onClick={() => setShowForm(false)}>Cancel</button>
                        <button className="btn btn-primary" onClick={handleSave} disabled={saving}>
                            {saving ? "Saving..." : editing ? "Save changes" : "Create product"}
                        </button>
                    </>
                }
            >
                {formError && <div className="alert alert-danger">{formError}</div>}

                <form onSubmit={handleSave}>
                    <div className="row">

                        <div className="col-md-6 mb-3">
                            <label className="form-label">Product name</label>
                            <input className="form-control" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
                        </div>

                        <div className="col-md-6 mb-3">
                            <label className="form-label">Category</label>
                            <select className="form-select" value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })}>
                                <option value="">Select a category...</option>
                                {categories.map((c) => (
                                    <option key={c.id} value={c.id}>{c.name}</option>
                                ))}
                            </select>
                        </div>

                        <div className="col-md-4 mb-3">
                            <label className="form-label">Cost price</label>
                            <input type="number" step="0.01" className="form-control" value={form.costPrice} onChange={(e) => setForm({ ...form, costPrice: e.target.value })} />
                        </div>

                        <div className="col-md-4 mb-3">
                            <label className="form-label">Selling price</label>
                            <input type="number" step="0.01" className="form-control" value={form.sellingPrice} onChange={(e) => setForm({ ...form, sellingPrice: e.target.value })} />
                            <small className="text-secondary">Without GST. GST is added at checkout.</small>
                        </div>

                        <div className="col-md-4 mb-3">
                            <label className="form-label">GST %</label>
                            <input type="number" step="0.01" className="form-control" value={form.gstRate} onChange={(e) => setForm({ ...form, gstRate: e.target.value })} />
                        </div>

                        <div className="col-12 mb-3">
                            <label className="form-label">Description</label>
                            <textarea rows="2" className="form-control" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
                        </div>

                        {/* stock fields only when adding a new product */}
                        {!editing && (
                            <>
                                <div className="col-md-6 mb-3">
                                    <label className="form-label">Opening stock</label>
                                    <input type="number" min="0" className="form-control" value={form.initialStock} onChange={(e) => setForm({ ...form, initialStock: e.target.value })} />
                                </div>
                                <div className="col-md-6 mb-3">
                                    <label className="form-label">Reorder level</label>
                                    <input type="number" min="0" className="form-control" value={form.reorderLevel} onChange={(e) => setForm({ ...form, reorderLevel: e.target.value })} />
                                    <small className="text-secondary">Low stock warning at or below this number.</small>
                                </div>
                            </>
                        )}

                    </div>
                </form>
            </Modal>

            {/* Add category */}
            <Modal
                open={showCategory}
                onClose={() => setShowCategory(false)}
                title="Add category"
                footer={
                    <>
                        <button className="btn btn-outline-secondary" onClick={() => setShowCategory(false)}>Cancel</button>
                        <button className="btn btn-primary" onClick={handleAddCategory} disabled={saving}>Create category</button>
                    </>
                }
            >
                <form onSubmit={handleAddCategory}>
                    <label className="form-label">Category name</label>
                    <input
                        className="form-control"
                        placeholder="e.g. Laptop, Mobile, Furniture"
                        value={categoryName}
                        onChange={(e) => setCategoryName(e.target.value)}
                        autoFocus
                    />
                </form>
            </Modal>

            {/* Delete category */}
            <Modal
                open={!!deletingCategory}
                onClose={() => setDeletingCategory(null)}
                title="Delete category?"
                footer={
                    <>
                        <button className="btn btn-outline-secondary" onClick={() => setDeletingCategory(null)}>Cancel</button>
                        <button className="btn btn-danger" onClick={handleDeleteCategory} disabled={saving}>Delete</button>
                    </>
                }
            >
                <p className="mb-0">
                    You are about to delete the category <strong>{deletingCategory?.name}</strong>.
                </p>
            </Modal>

            {/* Delete */}
            <Modal
                open={!!deleting}
                onClose={() => setDeleting(null)}
                title="Delete product?"
                footer={
                    <>
                        <button className="btn btn-outline-secondary" onClick={() => setDeleting(null)}>Cancel</button>
                        <button className="btn btn-danger" onClick={handleDelete} disabled={saving}>Delete</button>
                    </>
                }
            >
                <p className="mb-0">
                    You are about to delete <strong>{deleting?.name}</strong> ({deleting?.sku}).
                </p>
            </Modal>
        </>
    );
}

export default Products;
