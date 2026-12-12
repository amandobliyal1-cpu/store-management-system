import { useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

// every link and the roles that can see it
const LINKS = [
    { to: "/dashboard", label: "Dashboard", roles: ["ADMIN"] },
    { to: "/pos", label: "Point of Sale", roles: ["ADMIN", "CASHIER"] },
    { to: "/sales", label: "Sales", roles: ["ADMIN", "CASHIER"] },
    { to: "/returns", label: "Returns", roles: ["ADMIN", "CASHIER"] },
    { to: "/customers", label: "Customers", roles: ["ADMIN"] },
    { to: "/products", label: "Products", roles: ["ADMIN", "CASHIER"] },
    { to: "/inventory", label: "Inventory", roles: ["ADMIN", "CASHIER"] },
    { to: "/employees", label: "Employees", roles: ["ADMIN"] },
];

// Side menu on the left, top bar with user info, and the page in the middle.
// (kept in the Navbar file/name so App.jsx does not change)
function Navbar() {

    const { user, logout } = useAuth();
    const navigate = useNavigate();

    // on small screens the side menu is hidden until the user opens it
    const [menuOpen, setMenuOpen] = useState(false);

    const handleLogout = () => {
        logout();
        navigate("/login");
    };

    const visibleLinks = LINKS.filter((link) => link.roles.includes(user.role));

    return (
        <div className="app-layout">

            {/* dark background behind the menu on mobile */}
            {menuOpen && <div className="sidebar-overlay" onClick={() => setMenuOpen(false)}></div>}

            {/* ---------- Side menu ---------- */}
            <aside className={`sidebar ${menuOpen ? "open" : ""}`}>

                <div className="sidebar-brand">
                    <span className="fs-5 fw-bold">Store Management</span>
                </div>

                <ul className="nav flex-column p-3 gap-1">
                    {visibleLinks.map((link) => (
                        <li className="nav-item" key={link.to}>
                            <NavLink
                                to={link.to}
                                className="sidebar-link"
                                onClick={() => setMenuOpen(false)}
                            >
                                {link.label}
                            </NavLink>
                        </li>
                    ))}
                </ul>

            </aside>

            {/* ---------- Right side: top bar + page ---------- */}
            <div className="main-area">

                <header className="topbar">

                    <button
                        className="btn btn-outline-secondary d-lg-none"
                        onClick={() => setMenuOpen(true)}
                    >
                        Menu
                    </button>

                    <span className="text-secondary d-none d-lg-block">
                        {new Date().toLocaleDateString("en-IN", { dateStyle: "full" })}
                    </span>

                    <div className="d-flex align-items-center gap-3">
                        <div className="text-end lh-sm">
                            <div className="fw-semibold">{user.username}</div>
                            <small className="text-secondary">{user.role}</small>
                        </div>
                        <button className="btn btn-outline-secondary" onClick={handleLogout}>
                            Logout
                        </button>
                    </div>

                </header>

                <main className="p-3 p-md-4">
                    <Outlet />
                </main>

            </div>

        </div>
    );
}

export default Navbar;
