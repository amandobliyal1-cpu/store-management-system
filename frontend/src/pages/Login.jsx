import { useState } from "react";
import { Navigate, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function Login() {

    const { user, login, notice } = useAuth();
    const navigate = useNavigate();
    const location = useLocation();

    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    // already logged in -> go to the home page
    if (user) {
        return <Navigate to="/" replace />;
    }

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setLoading(true);

        try {
            await login(username.trim(), password);
            navigate(location.state?.from || "/", { replace: true });
        } catch (err) {
    if (err.status === 401 || err.status === 403) {
        setError("Invalid username or password. Please try again.");
    } else {
        setError(err.message || "Something went wrong. Please try again later.");
    }
}finally {
            setLoading(false);
        }
    };

    return (
        <div className="min-vh-100 d-flex align-items-center">

            <div className="container" style={{ maxWidth: "430px" }}>

                <h1 className="text-center fw-bold mb-4">
                    Store <span className="text-primary">Management</span>
                </h1>

                <div className="card border-0 shadow">
                    <div className="card-body p-4">

                        <h4 className="fw-bold mb-3">Sign in</h4>

                        {notice && <div className="alert alert-warning">{notice}</div>}
                        {error && <div className="alert alert-danger">{error}</div>}

                        <form onSubmit={handleSubmit}>

                            <div className="mb-3">
                                <label className="form-label">Username</label>
                                <input
                                    className="form-control"
                                    value={username}
                                    onChange={(e) => setUsername(e.target.value)}
                                    autoComplete="username"
                                    required
                                    autoFocus
                                />
                            </div>

                            <div className="mb-3">
                                <label className="form-label">Password</label>
                                <input
                                    type="password"
                                    className="form-control"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    autoComplete="current-password"
                                    required
                                />
                            </div>

                            <button className="btn btn-primary w-100" disabled={loading}>
                                {loading ? "Signing in..." : "Sign in"}
                            </button>

                        </form>

                    </div>
                </div>

            </div>

        </div>
    );
}

export default Login;
