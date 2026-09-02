import { useEffect, useState, useCallback } from 'react';
import { getAllCompanyTickets, getTicketById } from '../api/ticketApi';
import TicketCard from '../components/TicketCard';
import TicketDetailModal from '../components/TicketDetailModal';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';

const STATUS_FILTERS = ['ALL', 'OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'];

// EN: COMPANY_ADMIN's company-wide ticket list with status filters, for full
//     visibility over every ticket regardless of who created or claimed it.
// TR: COMPANY_ADMIN'in durum filtreli firma geneli ticket listesi; kim açmış veya
//     üstlenmiş olursa olsun her ticket üzerinde tam görünürlük sağlar.
export default function AllTickets() {
  const [tickets, setTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [selectedTicket, setSelectedTicket] = useState(null);

  const load = useCallback(() => {
    setLoading(true);
    getAllCompanyTickets(statusFilter === 'ALL' ? undefined : statusFilter)
      .then((res) => setTickets(res.content))
      .finally(() => setLoading(false));
  }, [statusFilter]);

  useEffect(() => {
    load();
  }, [load]);

  const openDetail = async (id) => {
    const ticket = await getTicketById(id);
    setSelectedTicket(ticket);
  };

  const handleUpdated = () => {
    setSelectedTicket(null);
    load();
  };

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      <h1 className="text-xl font-bold text-slate-800">All Tickets</h1>
      <p className="mt-1 text-sm text-slate-400">Company-wide visibility across all tickets</p>

      <div className="mt-4 flex gap-2">
        {STATUS_FILTERS.map((s) => (
          <button
            key={s}
            onClick={() => setStatusFilter(s)}
            className={`rounded-full px-3 py-1.5 text-xs font-medium ${
              statusFilter === s ? 'bg-brand-600 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
            }`}
          >
            {s.replace('_', ' ')}
          </button>
        ))}
      </div>

      <div className="mt-6 space-y-3">
        {loading ? (
          <LoadingSpinner />
        ) : tickets.length === 0 ? (
          <EmptyState title="No tickets found" description="Try a different status filter." />
        ) : (
          tickets.map((t) => (
            <TicketCard key={t.id} ticket={t} onClick={() => openDetail(t.id)} />
          ))
        )}
      </div>

      {selectedTicket && (
        <TicketDetailModal
          ticket={selectedTicket}
          onClose={() => setSelectedTicket(null)}
          onUpdated={handleUpdated}
        />
      )}
    </div>
  );
}
