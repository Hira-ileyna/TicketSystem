import { useEffect, useState } from 'react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import { getDashboardMetrics } from '../api/dashboardApi';
import LoadingSpinner from '../components/LoadingSpinner';

// EN: COMPANY_ADMIN analytics dashboard - shows ticket counts by status, average
//     resolution time, and a bar chart of active workload per employee.
// TR: COMPANY_ADMIN analitik dashboard'u - duruma göre ticket sayıları, ortalama
//     çözüm süresi ve çalışan bazlı aktif iş yükü çubuk grafiğini gösterir.
export default function Dashboard() {
  const [metrics, setMetrics] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getDashboardMetrics()
      .then(setMetrics)
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner label="Loading dashboard..." />;
  if (!metrics) return null;

  const cards = [
    { label: 'Total Tickets', value: metrics.totalTickets, color: 'bg-slate-100 text-slate-700' },
    { label: 'Open', value: metrics.openTickets, color: 'bg-blue-50 text-blue-700' },
    { label: 'In Progress', value: metrics.inProgressTickets, color: 'bg-amber-50 text-amber-700' },
    { label: 'Resolved', value: metrics.resolvedTickets, color: 'bg-emerald-50 text-emerald-700' },
    { label: 'Closed', value: metrics.closedTickets, color: 'bg-slate-100 text-slate-500' },
  ];

  const chartData = metrics.employeeWorkload.map((w) => ({
    name: w.employeeName,
    active: w.activeTicketCount,
  }));

  return (
    <div className="mx-auto max-w-6xl px-4 py-8">
      <h1 className="text-xl font-bold text-slate-800">Dashboard</h1>
      <p className="mt-1 text-sm text-slate-400">Overview of your company's support activity</p>

      {/* Metric cards / Metrik kartları */}
      <div className="mt-6 grid grid-cols-2 gap-4 md:grid-cols-5">
        {cards.map((c) => (
          <div key={c.label} className={`rounded-xl p-4 ${c.color}`}>
            <p className="text-2xl font-bold">{c.value}</p>
            <p className="mt-1 text-sm">{c.label}</p>
          </div>
        ))}
      </div>

      {/* Average resolution time / Ortalama çözüm süresi */}
      <div className="mt-6 rounded-xl border border-slate-200 bg-white p-5">
        <p className="text-sm font-semibold text-slate-600">Average Resolution Time</p>
        <p className="mt-1 text-2xl font-bold text-brand-600">
          {metrics.averageResolutionTimeMinutes != null
            ? `${Math.round(metrics.averageResolutionTimeMinutes)} min`
            : '—'}
        </p>
      </div>

      {/* Workload chart / İş yükü grafiği */}
      <div className="mt-6 rounded-xl border border-slate-200 bg-white p-5">
        <p className="mb-4 text-sm font-semibold text-slate-600">Employee Workload (Active Tickets)</p>
        {chartData.length === 0 ? (
          <p className="text-sm text-slate-400">No active assignments yet.</p>
        ) : (
          <ResponsiveContainer width="100%" height={280}>
            <BarChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" vertical={false} />
              <XAxis dataKey="name" tick={{ fontSize: 12 }} />
              <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
              <Tooltip />
              <Bar dataKey="active" fill="#4f46e5" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        )}
      </div>
    </div>
  );
}
