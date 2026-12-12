import { Navigate, Route, Routes } from "react-router-dom";

import { useAuth } from "./context/AuthContext";
import Navbar from "./Component/Navbar";
import ProtectedRoute from "./Component/ProtectedRoute";

import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import POS from "./pages/POS";
import Products from "./pages/Products";
import Inventory from "./pages/Inventory";
import Customers from "./pages/Customers";
import Sales from "./pages/Sales";
import Returns from "./pages/Returns";
import Employees from "./pages/Employees";

// "/" sends admins to the dashboard and cashiers to the POS screen
function Home() {
    const { user } = useAuth();
    return <Navigate to={user.role === "ADMIN" ? "/dashboard" : "/pos"} replace />;
}

function Unauthorized() {
    return (
        <div className="text-center py-5">
            <h2 className="fw-bold">Access denied</h2>
            <p className="text-secondary">Your role does not have permission to open this page.</p>
        </div>
    );
}

function NotFound() {
    return (
        <div className="text-center py-5">
            <h1 className="display-3 fw-bold text-primary">404</h1>
            <p className="text-secondary">Page not found.</p>
        </div>
    );
}

function App() {

    return (
        <Routes>

            <Route path="/login" element={<Login />} />

            {/* everything below needs a logged in user */}
            <Route element={<ProtectedRoute />}>
                <Route element={<Navbar />}>

                    <Route path="/" element={<Home />} />
                    <Route path="/unauthorized" element={<Unauthorized />} />

                    {/* pages for everyone */}
                    <Route path="/pos" element={<POS />} />
                    <Route path="/sales" element={<Sales />} />
                    <Route path="/returns" element={<Returns />} />
                    <Route path="/products" element={<Products />} />
                    <Route path="/inventory" element={<Inventory />} />

                    {/* admin only pages */}
                    <Route element={<ProtectedRoute roles={["ADMIN"]} />}>
                        <Route path="/dashboard" element={<Dashboard />} />
                        <Route path="/customers" element={<Customers />} />
                        <Route path="/employees" element={<Employees />} />
                    </Route>

                    <Route path="*" element={<NotFound />} />

                </Route>
            </Route>

        </Routes>
    );
}

export default App;
