import { useEffect, useState, useCallback } from 'react';
import { getMyAssignedTickets, getTicketById } from '../api/ticketApi';
import TicketCard from '../components/TicketCard';
import TicketDetailModal from '../components/TicketDetailModal';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';

// EN: "My Tickets" screen for EMPLOYEE - lists tickets currently assigned to the
//     logged-in employee, where they update status and add resolution notes.
// TR: EMPLOYEE için "Üzerimdeki İşler" ekranı - giriş yapan çalışana atanmış
//     ticketları listeler; burada durum güncellenir ve çözüm notları eklenir.
export default function MyTickets() {
  const [tickets, setTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedTicket, setSelectedTicket] = useState(null);

  const load = useCallback(() => {
    setLoading(true);
    getMyAssignedTickets()
      .then((res) => setTickets(res.content))
      .finally(() => setLoading(false));
  }, []);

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
      <h1 className="text-xl font-bold text-slate-800">My Tickets</h1>
      <p className="mt-1 text-sm text-slate-400">Tickets currently assigned to you</p>

      <div className="mt-6 space-y-3">
        {loading ? (
          <LoadingSpinner />
        ) : tickets.length === 0 ? (
          <EmptyState title="Nothing assigned to you" description="Claim a ticket from the pool to get started." />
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
