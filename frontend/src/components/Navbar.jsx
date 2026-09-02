import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const role = user?.role?.replace('ROLE_', '');

  const linkClass = ({ isActive }) =>
    `px-3 py-2 rounded-md text-sm font-medium transition ${
      isActive ? 'bg-brand-600 text-white' : 'text-slate-600 hover:bg-slate-100'
    }`;

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="bg-white border-b border-slate-200">
      <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3">
        <div className="flex items-center gap-6">
          <span className="text-lg font-bold text-brand-700">🎫 TicketSystem</span>

          <div className="flex gap-1">
            {role === 'SUPER_ADMIN' && (
              <NavLink to="/companies" className={linkClass}>Companies</NavLink>
            )}

            {role === 'COMPANY_ADMIN' && (
              <>
                <NavLink to="/" className={linkClass} end>Dashboard</NavLink>
                <NavLink to="/tickets" className={linkClass}>All Tickets</NavLink>
                <NavLink to="/staff" className={linkClass}>Staff & Customers</NavLink>
              </>
            )}

            {role === 'EMPLOYEE' && (
              <>
                <NavLink to="/" className={linkClass} end>Ticket Pool</NavLink>
                <NavLink to="/my-tickets" className={linkClass}>My Tickets</NavLink>
              </>
            )}

            {role === 'CUSTOMER' && (
              <>
                <NavLink to="/" className={linkClass} end>My Requests</NavLink>
                <NavLink to="/new-ticket" className={linkClass}>+ New Request</NavLink>
              </>
            )}
          </div>
        </div>

        <div className="flex items-center gap-3">
          <div className="text-right">
            <p className="text-sm font-medium text-slate-700">{user?.fullName}</p>
            <p className="text-xs text-slate-400">{user?.companyName || 'Platform Admin'}</p>
          </div>
          <button
            onClick={handleLogout}
            className="rounded-md border border-slate-200 px-3 py-1.5 text-sm text-slate-600 hover:bg-slate-100"
          >
            Logout
          </button>
        </div>
      </div>
    </nav>
  );
}