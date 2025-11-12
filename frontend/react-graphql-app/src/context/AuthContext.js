import React, { createContext, useContext, useState, useEffect } from 'react';
import apiClient from '../config/api';

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('token');
    const userData = localStorage.getItem('user');
    if (token && userData) {
      setUser(JSON.parse(userData));
    }
    setLoading(false);
  }, []);

  const login = async (email, password, authType = 'jwt') => {
    try {
      const endpoint = authType === 'jwt' ? '/auth/login/jwt' : '/auth/login/session';
      const response = await apiClient.post(endpoint, { email, password });
      const { token, refreshToken, userId, role, email: userEmail } = response.data;

      if (token) {
        localStorage.setItem('token', token);
        if (refreshToken) {
          localStorage.setItem('refreshToken', refreshToken);
        }
        const userData = { userId, role, email: userEmail };
        localStorage.setItem('user', JSON.stringify(userData));
        setUser(userData);
      }

      return response.data;
    } catch (error) {
      throw error;
    }
  };

  const register = async (email, password, role = 'PATIENT') => {
    try {
      const response = await apiClient.post('/auth/register', { email, password }, {
        params: { role }
      });
      return response.data;
    } catch (error) {
      throw error;
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout, loading }}>
      {children}
    </AuthContext.Provider>
  );
};

