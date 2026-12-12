
import { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import {
    getUsers,
    createUser,
    activateUser,
    deactivateUser,
    deleteUser,
} from "../services/api";
import DataTable from "../Component/DataTable";
import Modal from "../Component/Modal";

const emptyForm = {
    username: "",
    email: "",
    phone: "",
    password: "",
};

function Employees() {
    const { user: loggedInUser } = useAuth();

    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState(null);

    const [showAdd, setShowAdd] = useState(false);
    const [form, setForm] = useState(emptyForm);
    const [formError, setFormError] = useState("");

    const [removeUser, setRemoveUser] = useState(null);
    const [busy, setBusy] = useState(false);

    const loadUsers = () => {
        getUsers()
            .then(setUsers)
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        loadUsers();
    }, []);

    const showMessage = (type, text) => setMessage({ type, text });

    // ---------- add cashier ----------
    const handleAdd = async (e) => {
        e.preventDefault();
        setFormError("");

        if (form.username.trim().length < 3) {
            setFormError("Username must have at least 3 characters.");
            return;
        }

        if (!form.email.trim() && !form.phone.trim()) {
            setFormError("Enter an email, a phone number, or both.");
            return;
        }

        if (form.phone && !/^[0-9]{10}$/.test(form.phone)) {
            setFormError("Phone number must be exactly 10 digits.");
            return;
        }

        if (form.password.length < 8) {
            setFormError("Password must have at least 8 characters.");
            return;
        }

        setBusy(true);

        try {
            await createUser({
                username: form.username.trim(),
                email: form.email.trim() || undefined,
                phone: form.phone.trim() || undefined,
                password: form.password,
            });

            showMessage("success", "CASHIER account created.");
            setShowAdd(false);
            setForm(emptyForm);
            loadUsers();
        } catch (err) {
            setFormError(err.message);
        } finally {
            setBusy(false);
        }
    };

    // ---------- activate / deactivate ----------
    const handleToggleActive = async (user) => {
        try {
            if (user.active) {
                await deactivateUser(user.id);
            } else {
                await activateUser(user.id);
            }

            showMessage(
                "success",
                `${user.username} ${user.active ? "deactivated" : "activated"}.`
            );

            loadUsers();
        } catch (err) {
            showMessage("danger", err.message);
        }
    };

    // ---------- remove ----------
    const handleRemove = async () => {
        if (!removeUser) return;

        setBusy(true);

        try {
            await deleteUser(removeUser.id);
            showMessage("success", `${removeUser.username} removed.`);
            setRemoveUser(null);
            loadUsers();
        } catch (err) {
            showMessage("danger", err.message);
        } finally {
            setBusy(false);
        }
    };

    const columns = [
        {
            header: "Username",
            text: (u) => u.username,
            render: (u) => <strong>{u.username}</strong>,
        },
        {
            header: "Email",
            text: (u) => u.email,
        },
        {
            header: "Phone",
            text: (u) => u.phone,
        },
        {
            header: "Role",
            render: (u) => (
                <span
                    className={`badge ${
                        u.role === "ADMIN" ? "bg-primary" : "bg-info text-dark"
                    }`}
                >
                    {u.role}
                </span>
            ),
        },
        {
            header: "Status",
            text: (u) => (u.active ? "Active" : "Inactive"),
            render: (u) => (
                <span className={`badge ${u.active ? "bg-success" : "bg-secondary"}`}>
                    {u.active ? "Active" : "Inactive"}
                </span>
            ),
        },
        {
            header: "Actions",
            right: true,
            render: (u) => (
                <div className="d-flex gap-2 justify-content-end">
                    <button
                        className="btn btn-outline-secondary btn-sm"
                        onClick={() => handleToggleActive(u)}
                    >
                        {u.active ? "Deactivate" : "Activate"}
                    </button>

                    {u.id !== loggedInUser.userId && (
                        <button
                            className="btn btn-outline-danger btn-sm"
                            onClick={() => setRemoveUser(u)}
                        >
                            Remove
                        </button>
                    )}
                </div>
            ),
        },
    ];

    return (
        <>
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2 className="fw-bold mb-0">Employees</h2>

                <button
                    className="btn btn-primary"
                    onClick={() => {
                        setShowAdd(true);
                        setFormError("");
                    }}
                >
                    Add Employee
                </button>
            </div>

            {message && (
                <div className={`alert alert-${message.type} d-flex justify-content-between`}>
                    {message.text}
                    <button
                        className="btn-close"
                        onClick={() => setMessage(null)}
                    ></button>
                </div>
            )}

            <DataTable
                rows={users}
                columns={columns}
                rowKey={(u) => u.id}
                loading={loading}
                error={error}
                searchPlaceholder="Search username, email or phone..."
                emptyText="No employee accounts found."
            />

            {/* Add employee */}
            <Modal
                open={showAdd}
                onClose={() => setShowAdd(false)}
                title="Add cashier"
                footer={
                    <>
                        <button
                            className="btn btn-outline-secondary"
                            onClick={() => setShowAdd(false)}
                        >
                            Cancel
                        </button>

                        <button
                            className="btn btn-primary"
                            onClick={handleAdd}
                            disabled={busy}
                        >
                            {busy ? "Saving..." : "Create account"}
                        </button>
                    </>
                }
            >
                {formError && (
                    <div className="alert alert-danger">{formError}</div>
                )}

                <form onSubmit={handleAdd}>
                    <div className="mb-3">
                        <label className="form-label">Username</label>
                        <input
                            className="form-control"
                            value={form.username}
                            onChange={(e) =>
                                setForm({ ...form, username: e.target.value })
                            }
                        />
                    </div>

                    <div className="mb-3">
                        <label className="form-label">Email (optional)</label>
                        <input
                            type="email"
                            className="form-control"
                            value={form.email}
                            onChange={(e) =>
                                setForm({ ...form, email: e.target.value })
                            }
                        />
                    </div>

                    <div className="mb-3">
                        <label className="form-label">Phone (optional, 10 digits)</label>
                        <input
                            className="form-control"
                            maxLength={10}
                            value={form.phone}
                            onChange={(e) =>
                                setForm({
                                    ...form,
                                    phone: e.target.value.replace(/\D/g, ""),
                                })
                            }
                        />
                    </div>

                    <div className="mb-3">
                        <label className="form-label">Password (minimum 8 characters)</label>
                        <input
                            type="password"
                            className="form-control"
                            value={form.password}
                            onChange={(e) =>
                                setForm({ ...form, password: e.target.value })
                            }
                        />
                    </div>

                    <div className="alert alert-info mb-0">
                        New employee accounts are automatically assigned the CASHIER role.
                    </div>
                </form>
            </Modal>

            {/* Remove employee */}
            <Modal
                open={!!removeUser}
                onClose={() => setRemoveUser(null)}
                title="Remove employee?"
                footer={
                    <>
                        <button
                            className="btn btn-outline-secondary"
                            onClick={() => setRemoveUser(null)}
                        >
                            Cancel
                        </button>

                        <button
                            className="btn btn-danger"
                            onClick={handleRemove}
                            disabled={busy}
                        >
                            {busy ? "Removing..." : "Remove"}
                        </button>
                    </>
                }
            >
                <p className="mb-0">
                    Remove <strong>{removeUser?.username}</strong> permanently?
                    They will no longer be able to sign in.
                </p>
            </Modal>
        </>
    );
}

export default Employees;
