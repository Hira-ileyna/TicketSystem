import { createContext, useContext, useState, useCallback } from 'react';
import { login as loginApi } from '../api/authApi';

// EN: Global authentication context - holds the current user (id, role, companyId, name)
//     and exposes login/logout helpers. Persists the JWT + user info in localStorage so
//     a page refresh doesn't log the user out.
// TR: Global kimlik doğrulama context'i - mevcut kullanıcıyı (id, role, companyId, ad)
//     tutar ve login/logout yardımcı fonksiyonlarını dışa açar. JWT + kullanıcı bilgisini
//     localStorage'da saklar, böylece sayfa yenilemesi kullanıcıyı oturumdan atmaz.

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('user');
    return stored ? JSON.parse(stored) : null;
  });

  const login = useCallback(async (email, password) => {
    const data = await loginApi(email, password);
    const currentUser = {
      userId: data.userId,
      fullName: data.fullName,
      email: data.email,
      role: data.role,
      companyId: data.companyId,
      companyName: data.companyName,
    };
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(currentUser));
    setUser(currentUser);
    return currentUser;
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{ user, login, logout, isAuthenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  );
}

// EN: Convenience hook so components don't import useContext + AuthContext separately
// TR: Bileşenlerin useContext + AuthContext'i ayrı ayrı import etmemesi için yardımcı hook
export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within an AuthProvider');
  return ctx;
}
