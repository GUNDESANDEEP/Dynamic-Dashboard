import { createContext, useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import authService from '../services/authService';

const AuthContext = createContext(null);

const decodeToken = (token) => {
  try {
    const payload = token.split('.')[1];
    const decoded = JSON.parse(atob(payload));
    return {
      username: decoded.sub || decoded.username,
      role: decoded.role || 'USER',
      exp: decoded.exp,
    };
  } catch {
    return null;
  }
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(localStorage.getItem('token'));
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const storedToken = localStorage.getItem('token');
    if (storedToken) {
      const decoded = decodeToken(storedToken);
      if (decoded && decoded.exp * 1000 > Date.now()) {
        setUser(decoded);
        setToken(storedToken);
      } else {
        localStorage.removeItem('token');
        setToken(null);
        setUser(null);
      }
    }
    setLoading(false);
  }, []);

  const login = async (username, password) => {
    const data = await authService.login(username, password);
    const jwt = data.token || data;
    localStorage.setItem('token', jwt);
    setToken(jwt);
    const decoded = decodeToken(jwt);
    const userObj = {
      username: data.username || decoded?.username,
      role: data.role || decoded?.role || 'ROLE_USER',
    };
    setUser(userObj);
    return userObj;
  };

  const register = async (username, email, password) => {
    const data = await authService.register(username, email, password);
    const jwt = data.token || data;
    localStorage.setItem('token', jwt);
    setToken(jwt);
    const decoded = decodeToken(jwt);
    const userObj = {
      username: data.username || decoded?.username,
      role: data.role || decoded?.role || 'ROLE_USER',
    };
    setUser(userObj);
    return userObj;
  };

  const logout = () => {
    localStorage.removeItem('token');
    setToken(null);
    setUser(null);
  };

  const isAuthenticated = () => !!token;

  return (
    <AuthContext.Provider value={{ user, token, loading, login, register, logout, isAuthenticated }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

export default AuthContext;
