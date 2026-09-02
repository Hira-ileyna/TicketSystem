import { useEffect, useState, useCallback } from 'react';
import { getTicketPool, getTicketById } from '../api/ticketApi';
import TicketCard from '../components/TicketCard';
import TicketDetailModal from '../components/TicketDetailModal';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';

// EN: Ticket pool screen for EMPLOYEE - lists unassigned OPEN tickets that can be
//     claimed with a single click, refreshing the list after each claim.
// TR: EMPLOYEE için ticket havuzu ekranı - tek tıkla üstlenilebilecek atanmamış
//     OPEN ticketları listeler ve her üstlenmeden sonra listeyi yeniler.
export default function TicketPool() {
  const [tickets, setTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedTicket, setSelectedTicket] = useState(null);

  const loadPool = useCallback(() => {
    setLoading(true);
    getTicketPool()
      .then((res) => setTickets(res.content))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    loadPool();
  }, [loadPool]);

  const openDetail = async (id) => {
    const ticket = await getTicketById(id);
    setSelectedTicket(ticket);
  };

  const handleUpdated = () => {
    setSelectedTicket(null);
    loadPool();
  };

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      <h1 className="text-xl font-bold text-slate-800">Ticket Pool</h1>
      <p className="mt-1 text-sm text-slate-400">Unassigned tickets waiting to be claimed</p>

      <div className="mt-6 space-y-3">
        {loading ? (
          <LoadingSpinner />
        ) : tickets.length === 0 ? (
          <EmptyState title="Pool is empty" description="No unassigned tickets right now. Nice work!" />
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
