import { useEffect, useState } from "react";
import { getCustomers, updateCustomer, getSalesByCustomer } from "../services/api";
import { formatDate, formatMoney } from "../utils/format";
import DataTable from "../Component/DataTable";
import Modal from "../Component/Modal";

function Customers() {

    const [customers, setCustomers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // viewing a customer
    const [selected, setSelected] = useState(null);
    const [history, setHistory] = useState([]);

    // editing a customer
    const [editing, setEditing] = useState(null);
    const [form, setForm] = useState({ name: "", phone: "", email: "", address: "" });
    const [formError, setFormError] = useState("");
    const [saving, setSaving] = useState(false);

    const loadCustomers = () => {
        getCustomers()
            .then(setCustomers)
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        loadCustomers();
    }, []);

    // open the details popup and load that customer's purchases
    const openCustomer = async (customer) => {
        setSelected(customer);
        setHistory([]);
        try {
            const sales = await getSalesByCustomer(customer.id);
            setHistory([...sales].reverse());
        } catch (err) {
            setHistory([]);
        }
    };

    const openEdit = (customer) => {
        setEditing(customer);
        setFormError("");
        setForm({
            name: customer.name ?? "",
            phone: customer.phone ?? "",
            email: customer.email ?? "",
            address: customer.address ?? "",
        });
    };

    const handleSave = async (e) => {
        e.preventDefault();

        // simple checks before we call the backend
        if (!form.name.trim()) {
            setFormError("Customer name is required.");
            return;
        }
        if (form.phone && !/^[0-9]{10}$/.test(form.phone)) {
            setFormError("Phone number must be exactly 10 digits.");
            return;
        }
        if (form.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
            setFormError("Enter a valid email address.");
            return;
        }

        setSaving(true);
        try {
            await updateCustomer(editing.id, {
                name: form.name.trim(),
                phone: form.phone || undefined,
                email: form.email || undefined,
                address: form.address || undefined,
            });
            setEditing(null);
            loadCustomers();
        } catch (err) {
            setFormError(err.message);
        } finally {
            setSaving(false);
        }
    };

    const lifetimeValue = history.reduce((sum, sale) => sum + sale.totalAmount, 0);

    const columns = [
        { header: "Name", text: (c) => c.name, render: (c) => <strong>{c.name}</strong> },
        { header: "Phone", text: (c) => c.phone },
        { header: "Email", text: (c) => c.email },
        { header: "Address", text: (c) => c.address },
        {
            header: "",
            right: true,
            render: (c) => (
                <button
                    className="btn btn-outline-secondary btn-sm"
                    onClick={(e) => { e.stopPropagation(); openEdit(c); }}
                >
                    Edit
                </button>
            ),
        },
    ];

    return (
        <>
            <h2 className="fw-bold mb-4">Customers</h2>

            <DataTable
                rows={customers}
                columns={columns}
                rowKey={(c) => c.id}
                loading={loading}
                error={error}
                searchPlaceholder="Search name, phone or email..."
                emptyText="No customers yet. Customers are saved when you make a sale."
                onRowClick={openCustomer}
            />

            {/* Details popup */}
            <Modal open={!!selected} onClose={() => setSelected(null)} title={selected?.name ?? ""} large>
                {selected && (
                    <>
                        <p className="mb-1"><strong>Phone:</strong> {selected.phone || "—"}</p>
                        <p className="mb-1"><strong>Email:</strong> {selected.email || "—"}</p>
                        <p className="mb-3"><strong>Address:</strong> {selected.address || "—"}</p>

                        <h6 className="fw-bold">Purchase history</h6>

                        {history.length === 0 ? (
                            <p className="text-secondary">No purchases yet.</p>
                        ) : (
                            <>
                                <p className="text-secondary">
                                    {history.length} purchases · lifetime value{" "}
                                    <strong className="text-primary">{formatMoney(lifetimeValue)}</strong>
                                </p>
                                <ul className="list-group">
                                    {history.map((sale) => (
                                        <li className="list-group-item d-flex justify-content-between" key={sale.id}>
                                            <span>
                                                Sale #{sale.id} · {formatDate(sale.saleDate)} · {sale.items.length} items
                                            </span>
                                            <span>{formatMoney(sale.totalAmount)}</span>
                                        </li>
                                    ))}
                                </ul>
                            </>
                        )}
                    </>
                )}
            </Modal>

            {/* Edit popup */}
            <Modal
                open={!!editing}
                onClose={() => setEditing(null)}
                title="Edit customer"
                footer={
                    <>
                        <button className="btn btn-outline-secondary" onClick={() => setEditing(null)}>Cancel</button>
                        <button className="btn btn-primary" onClick={handleSave} disabled={saving}>
                            {saving ? "Saving..." : "Save"}
                        </button>
                    </>
                }
            >
                {formError && <div className="alert alert-danger">{formError}</div>}

                <form onSubmit={handleSave}>
                    <div className="mb-3">
                        <label className="form-label">Name</label>
                        <input className="form-control" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
                    </div>
                    <div className="mb-3">
                        <label className="form-label">Phone</label>
                        <input
                            className="form-control"
                            maxLength={10}
                            value={form.phone}
                            onChange={(e) => setForm({ ...form, phone: e.target.value.replace(/\D/g, "") })}
                        />
                    </div>
                    <div className="mb-3">
                        <label className="form-label">Email</label>
                        <input className="form-control" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
                    </div>
                    <div className="mb-3">
                        <label className="form-label">Address</label>
                        <input className="form-control" value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
                    </div>
                </form>
            </Modal>
        </>
    );
}

export default Customers;
