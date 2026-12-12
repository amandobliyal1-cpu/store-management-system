import { createContext, useContext, useEffect, useState } from "react";
import { login as loginApi, saveToken, clearToken, getToken, setUnauthorizedHandler } from "../services/api";

const AuthContext = createContext(null);

const SESSION_KEY = "store.session";

// read the saved user (if the token is gone, the user is logged out)
function loadSession() {
    try {
        if (!getToken()) return null;
        return JSON.parse(sessionStorage.getItem(SESSION_KEY));
    } catch {
        return null;
    }
}

export function AuthProvider({ children }) {

    const [user, setUser] = useState(loadSession);
    const [notice, setNotice] = useState("");

    const logout = () => {
        clearToken();
        sessionStorage.removeItem(SESSION_KEY);
        setUser(null);
    };

    // if the server says 401 (token expired), send the user back to login
    useEffect(() => {
        setUnauthorizedHandler(() => {
            logout();
            setNotice("Your session has expired. Please sign in again.");
        });
    }, []);

    const login = async (username, password) => {
        const data = await loginApi(username, password);

        saveToken(data.token);

        const loggedIn = {
            userId: data.userId,
            username: data.username,
            email: data.email,
            role: data.role,
        };
        sessionStorage.setItem(SESSION_KEY, JSON.stringify(loggedIn));
        setUser(loggedIn);
        setNotice("");
    };

    return (
        <AuthContext.Provider value={{ user, login, logout, notice }}>
            {children}
        </AuthContext.Provider>
    );
}

export const useAuth = () => useContext(AuthContext);
