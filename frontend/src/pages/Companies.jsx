import { useEffect, useState, useCallback } from 'react';
import { getAllCompanies, createCompany, setCompanyActiveStatus } from '../api/companyApi';
import LoadingSpinner from '../components/LoadingSpinner';

const EMPTY_FORM = {
  name: '', code: '', contactEmail: '', phone: '',
  adminFullName: '', adminEmail: '', adminPassword: '',
};

// EN: SUPER_ADMIN screen for platform-wide tenant management - create new client
//     companies (which also provisions their first COMPANY_ADMIN) and toggle their status.
// TR: Platform genelinde kiracı yönetimi için SUPER_ADMIN ekranı - yeni müşteri
//     firmaları oluşturma (ilk COMPANY_ADMIN'i de birlikte oluşturur) ve durumlarını değiştirme.
export default function Companies() {
  const [companies, setCompanies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const load = useCallback(() => {
    setLoading(true);
    getAllCompanies().then(setCompanies).finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const handleChange = (field) => (e) => setForm((f) => ({ ...f, [field]: e.target.value }));

  const handleCreate = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await createCompany(form);
      setForm(EMPTY_FORM);
      setShowForm(false);
      load();
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to create company');
    } finally {
      setSubmitting(false);
    }
  };

  const toggleActive = async (company) => {
    const currentStatus = company.active ?? company.isActive ?? false;
    await setCompanyActiveStatus(company.id, !currentStatus);
    load();
  };

  return (
    <div className="mx-auto max-w-5xl px-4 py-8">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-slate-800">Companies</h1>
          <p className="mt-1 text-sm text-slate-400">All tenant companies on the platform</p>
        </div>
        <button
          onClick={() => setShowForm((s) => !s)}
          className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700"
        >
          {showForm ? 'Cancel' : '+ New Company'}
        </button>
      </div>

      {showForm && (
        <form onSubmit={handleCreate} className="mt-4 space-y-4 rounded-xl border border-slate-200 bg-white p-5">
          <p className="text-xs font-semibold uppercase text-slate-400">Company Info</p>
          <div className="grid grid-cols-2 gap-3">
            <input required placeholder="Company name" value={form.name} onChange={handleChange('name')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none" />
            <input required placeholder="Company code (e.g. ACME01)" value={form.code} onChange={handleChange('code')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none" />
            <input type="email" placeholder="Contact email" value={form.contactEmail} onChange={handleChange('contactEmail')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none" />
            <input placeholder="Phone" value={form.phone} onChange={handleChange('phone')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none" />
          </div>

          <p className="pt-2 text-xs font-semibold uppercase text-slate-400">First Company Admin</p>
          <div className="grid grid-cols-3 gap-3">
            <input required placeholder="Admin full name" value={form.adminFullName} onChange={handleChange('adminFullName')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none" />
            <input required type="email" placeholder="Admin email" value={form.adminEmail} onChange={handleChange('adminEmail')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none" />
            <input required type="password" placeholder="Admin password" value={form.adminPassword} onChange={handleChange('adminPassword')}
              className="rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none" />
          </div>

          {error && <p className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}

          <button type="submit" disabled={submitting}
            className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700 disabled:opacity-50">
            {submitting ? 'Creating...' : 'Create Company'}
          </button>
        </form>
      )}

      <div className="mt-6 overflow-hidden rounded-xl border border-slate-200 bg-white">
        {loading ? (
          <LoadingSpinner />
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-left text-xs uppercase text-slate-400">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Code</th>
                <th className="px-4 py-3">Users</th>
                <th className="px-4 py-3">Tickets</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3"></th>
              </tr>
            </thead>
            <tbody>
              {companies.map((c) => {
                const isCompanyActive = c.active ?? c.isActive ?? false;
                return (
                  <tr key={c.id} className="border-t border-slate-100">
                    <td className="px-4 py-3 font-medium text-slate-700">{c.name}</td>
                    <td className="px-4 py-3 text-slate-500">{c.code}</td>
                    <td className="px-4 py-3 text-slate-500">{c.totalUsers}</td>
                    <td className="px-4 py-3 text-slate-500">{c.totalTickets}</td>
                    <td className="px-4 py-3">
                      <span className={`badge ${isCompanyActive ? 'badge-resolved' : 'badge-closed'}`}>
                        {isCompanyActive ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-right">
                      <button onClick={() => toggleActive(c)} className="text-xs font-medium text-brand-600 hover:underline">
                        {isCompanyActive ? 'Deactivate' : 'Activate'}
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
