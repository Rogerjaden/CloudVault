import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { API } from '../api/client';

const Ctx = createContext();
export const useAuth = () => useContext(Ctx);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(!!localStorage.getItem('token'));
  const refresh = useCallback(() => API.me().then(setUser), []);

  useEffect(() => {
    if (localStorage.getItem('token'))
      refresh().catch(() => localStorage.removeItem('token')).finally(() => setLoading(false));
    const out = () => setUser(null);
    window.addEventListener('auth:expired', out);
    return () => window.removeEventListener('auth:expired', out);
  }, [refresh]);

  const login = async (b) => {
    const r = await API.login({ email: b.email, password: b.password });
    localStorage.setItem('token', r.accessToken);
    setUser(r.user);
  };
  const register = async (b) => { await API.register(b); await login(b); };
  const logout = () => { localStorage.removeItem('token'); setUser(null); };

  return <Ctx.Provider value={{ user, loading, login, register, logout, refresh }}>{children}</Ctx.Provider>;
}
