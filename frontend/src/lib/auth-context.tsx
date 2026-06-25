"use client";
import { createContext, useContext, useEffect, useState } from "react";

interface AuthState {
  token: string | null;
  username: string | null;
  userId: number | null;
}

interface AuthContextType extends AuthState {
  setAuth: (auth: AuthState) => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [auth, setAuthState] = useState<AuthState>({
    token: null,
    username: null,
    userId: null,
  });

  useEffect(() => {
    const stored = sessionStorage.getItem("auth");
    if (stored) {
      try {
        setAuthState(JSON.parse(stored));
      } catch {
        sessionStorage.removeItem("auth");
      }
    }
  }, []);

  const setAuth = (state: AuthState) => {
    setAuthState(state);
    sessionStorage.setItem("auth", JSON.stringify(state));
  };

  const logout = () => {
    setAuthState({ token: null, username: null, userId: null });
    sessionStorage.removeItem("auth");
  };

  return (
    <AuthContext.Provider value={{ ...auth, setAuth, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be inside AuthProvider");
  return ctx;
}
