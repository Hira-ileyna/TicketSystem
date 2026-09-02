import { useEffect, useState, useCallback } from 'react';
import { getCompanyUsers, createUser, setUserActiveStatus } from '../api/userApi';
import LoadingSpinner from '../components/LoadingSpinner';

const TABS = [
  { label: 'ALL', value: undefined },
  { label: 'EMPLOYEE', value: 'ROLE_EMPLOYEE' },
  { label: 'CUSTOMER', value: 'ROLE_CUSTOMER' },
];

const INITIAL_FORM = {
  fullName: '',
  email: '',
  password: '',
  role: 'ROLE_EMPLOYEE',
};

export default function StaffManagement() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedTab, setSelectedTab] = useState(TABS[0]);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(INITIAL_FORM);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const load = useCallback(() => {
    setLoading(true);
    getCompanyUsers(selectedTab.value)
      .then(setUsers)
      .finally(() => setLoading(false));
  }, [selectedTab]);

  useEffect(() => {
    load();
  }, [load]);

  const handleChange = (field) => (e) => setForm((f) => ({ ...f, [field]: e.target.value }));

  const handleCreate = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await createUser(form);
      setForm(INITIAL_FORM);
      setShowForm(false);
      load();
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to create user');
    } finally {
      setSubmitting(false);
    }
  };

  const toggleActive = async (user) => {
    const currentStatus = user.active ?? user.isActive ?? false;
    await setUserActiveStatus(user.id, !currentStatus);
    load();
  };

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-slate-800">Staff & Customers</h1>
          <p className="mt-1 text-sm text-slate-400">Manage your company's team and customer accounts</p>
        </div>
        <button
          onClick={() => setShowForm((s) => !s)}
          className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700"
        >
          {showForm ? 'Cancel' : '+ New User'}
        </button>
      </div>

      {showForm && (
        <form onSubmit={handleCreate} className="mt-4 space-y-3 rounded-xl border border-slate-200 bg-white p-5">
          <div className="grid grid-cols-2 gap-3">
            <input
              required
              placeholder="Full name"
              value={form.fullName}
              onChange={handleChange('fullName')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none"
            />
            <input
              required
              type="email"
              placeholder="Email"
              value={form.email}
              onChange={handleChange('email')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none"
            />
            <input
              required
              type="password"
              placeholder="Password"
              value={form.password}
              onChange={handleChange('password')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none"
            />
            <select
              value={form.role}
              onChange={handleChange('role')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none"
            >
              <option value="ROLE_EMPLOYEE">Employee</option>
              <option value="ROLE_CUSTOMER">Customer</option>
            </select>
          </div>
          {error && <p className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}
          <button
            type="submit"
            disabled={submitting}
            className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700 disabled:opacity-50"
          >
            {submitting ? 'Creating...' : 'Create User'}
          </button>
        </form>
      )}

      <div className="mt-6 flex gap-2">
        {TABS.map((t) => (
          <button
            key={t.label}
            onClick={() => setSelectedTab(t)}
            className={`rounded-full px-3 py-1.5 text-xs font-medium ${
              selectedTab.label === t.label ? 'bg-brand-600 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      <div className="mt-4 overflow-hidden rounded-xl border border-slate-200 bg-white">
        {loading ? (
          <LoadingSpinner />
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-left text-xs uppercase text-slate-400">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">Role</th>
                <th className="px-4 py-3">Active Tickets</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3"></th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => {
                const isUserActive = u.active ?? u.isActive ?? false;
                return (
                  <tr key={u.id} className="border-t border-slate-100">
                    <td className="px-4 py-3 font-medium text-slate-700">{u.fullName}</td>
                    <td className="px-4 py-3 text-slate-500">{u.email}</td>
                    <td className="px-4 py-3 text-slate-500">{u.role?.replace('ROLE_', '')}</td>
                    <td className="px-4 py-3 text-slate-500">{u.openTicketCount ?? 0}</td>
                    <td className="px-4 py-3">
                      <span className={`badge ${isUserActive ? 'badge-resolved' : 'badge-closed'}`}>
                        {isUserActive ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-right">
                      <button
                        onClick={() => toggleActive(u)}
                        className="text-xs font-medium text-brand-600 hover:underline"
                      >
                        {isUserActive ? 'Deactivate' : 'Activate'}
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}