import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Layout } from 'antd';
import { AuthProvider } from './context/AuthContext';
import AppLayout from './components/layout/AppLayout';
import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import PatientDashboard from './pages/patient/Dashboard';
import DoctorDashboard from './pages/doctor/Dashboard';
import AdminDashboard from './pages/admin/Dashboard';
import ReceptionistDashboard from './pages/receptionist/Dashboard';
import ProtectedRoute from './components/auth/ProtectedRoute';

const { Content } = Layout;

function AppContent() {
  const user = JSON.parse(localStorage.getItem('user') || 'null');

  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route
          path="/*"
          element={
            <ProtectedRoute>
              <AppLayout>
                <Content style={{ padding: '24px', minHeight: '100vh' }}>
                  <Routes>
                    <Route
                      path="/patient/*"
                      element={
                        user?.role === 'PATIENT' ? (
                          <PatientDashboard />
                        ) : (
                          <Navigate to="/login" />
                        )
                      }
                    />
                    <Route
                      path="/doctor/*"
                      element={
                        user?.role === 'DOCTOR' ? (
                          <DoctorDashboard />
                        ) : (
                          <Navigate to="/login" />
                        )
                      }
                    />
                    <Route
                      path="/admin/*"
                      element={
                        user?.role === 'ADMIN' ? (
                          <AdminDashboard />
                        ) : (
                          <Navigate to="/login" />
                        )
                      }
                    />
                    <Route
                      path="/receptionist/*"
                      element={
                        user?.role === 'RECEPTIONIST' ? (
                          <ReceptionistDashboard />
                        ) : (
                          <Navigate to="/login" />
                        )
                      }
                    />
                    <Route path="/" element={<Navigate to="/login" />} />
                  </Routes>
                </Content>
              </AppLayout>
            </ProtectedRoute>
          }
        />
      </Routes>
    </Router>
  );
}

function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}

export default App;
