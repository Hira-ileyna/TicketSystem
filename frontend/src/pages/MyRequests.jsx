import { useEffect, useState, useCallback } from 'react';
import { getMyCreatedTickets, getTicketById } from '../api/ticketApi';
import TicketCard from '../components/TicketCard';
import TicketDetailModal from '../components/TicketDetailModal';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';

// EN: "My Requests" screen for CUSTOMER - lists support tickets they've opened and
//     lets them track status/responses; they can also add follow-up notes.
// TR: CUSTOMER için "Taleplerim" ekranı - açtıkları destek taleplerini listeler ve
//     durum/yanıtları takip etmelerini sağlar; ayrıca takip notu ekleyebilirler.
export default function MyRequests() {
  const [tickets, setTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedTicket, setSelectedTicket] = useState(null);

  const load = useCallback(() => {
    setLoading(true);
    getMyCreatedTickets()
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
      <h1 className="text-xl font-bold text-slate-800">My Requests</h1>
      <p className="mt-1 text-sm text-slate-400">Support tickets you've submitted</p>

      <div className="mt-6 space-y-3">
        {loading ? (
          <LoadingSpinner />
        ) : tickets.length === 0 ? (
          <EmptyState title="No requests yet" description="Open a new support request to get help." />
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
