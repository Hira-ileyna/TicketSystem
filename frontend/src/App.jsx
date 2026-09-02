import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Navbar from './components/Navbar';

import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import AllTickets from './pages/AllTickets';
import StaffManagement from './pages/StaffManagement';
import TicketPool from './pages/TicketPool';
import MyTickets from './pages/MyTickets';
import MyRequests from './pages/MyRequests';
import NewTicket from './pages/NewTicket';
import Companies from './pages/Companies';

function RoleHome() {
  const { user } = useAuth();
  console.log("Mevcut User Bilgisi:", user);

  switch (user?.role) {
    case 'SUPER_ADMIN':
    case 'ROLE_SUPER_ADMIN': 
      return <Companies />;
    case 'COMPANY_ADMIN':
    case 'ROLE_COMPANY_ADMIN': 
      return <Dashboard />;
    case 'EMPLOYEE':
    case 'ROLE_EMPLOYEE': 
      return <TicketPool />;
    case 'CUSTOMER':
    case 'ROLE_CUSTOMER': 
      return <MyRequests />;
    default: 
      return (
        <div className="p-8 text-center text-red-500">
          Rol eşleşmedi veya kullanıcı bulunamadı! Rol: {user?.role || "Tanımsız"}
        </div>
      );
  }
}

function Layout({ children }) {
  return (
    <div className="min-h-screen bg-slate-50">
      <Navbar />
      <main className="max-w-7xl mx-auto px-4 py-6">
        {children}
      </main>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />

          <Route path="/" element={
            <ProtectedRoute>
              <Layout><RoleHome /></Layout>
            </ProtectedRoute>
          } />

          <Route path="/companies" element={
            <ProtectedRoute allowedRoles={['SUPER_ADMIN', 'ROLE_SUPER_ADMIN']}>
              <Layout><Companies /></Layout>
            </ProtectedRoute>
          } />

          <Route path="/tickets" element={
            <ProtectedRoute allowedRoles={['COMPANY_ADMIN', 'ROLE_COMPANY_ADMIN']}>
              <Layout><AllTickets /></Layout>
            </ProtectedRoute>
          } />

          <Route path="/staff" element={
            <ProtectedRoute allowedRoles={['COMPANY_ADMIN', 'ROLE_COMPANY_ADMIN']}>
              <Layout><StaffManagement /></Layout>
            </ProtectedRoute>
          } />

          <Route path="/my-tickets" element={
            <ProtectedRoute allowedRoles={['EMPLOYEE', 'ROLE_EMPLOYEE']}>
              <Layout><MyTickets /></Layout>
            </ProtectedRoute>
          } />

          <Route path="/new-ticket" element={
            <ProtectedRoute allowedRoles={['CUSTOMER', 'ROLE_CUSTOMER']}>
              <Layout><NewTicket /></Layout>
            </ProtectedRoute>
          } />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}