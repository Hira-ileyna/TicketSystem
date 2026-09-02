import { useState } from 'react';
import StatusBadge from './StatusBadge';
import PriorityBadge from './PriorityBadge';
import { useAuth } from '../context/AuthContext';
import { updateTicketStatus, addTicketNote, claimTicket } from '../api/ticketApi';

export default function TicketDetailModal({ ticket, onClose, onUpdated }) {
  const { user } = useAuth();
  const [note, setNote] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  if (!ticket) return null;

  // ROLE_EMPLOYEE veya EMPLOYEE formatlarının ikisini de destekler
  const userRole = user?.role?.replace('ROLE_', '');
  const currentUserId = user?.userId ?? user?.id;
  const assignedId = ticket.assignedToId ?? ticket.assignedTo?.id;

  const isMyTicket = assignedId && currentUserId && String(assignedId) === String(currentUserId);
  const isUnassigned = !assignedId;

  const canClaim = userRole === 'EMPLOYEE' && isUnassigned && ticket.status === 'OPEN';
  const canResolve = userRole === 'EMPLOYEE' && isMyTicket && (ticket.status === 'IN_PROGRESS' || ticket.status === 'OPEN');
  const canClose = ((userRole === 'EMPLOYEE' && isMyTicket) || userRole === 'COMPANY_ADMIN') && ticket.status === 'RESOLVED';
  const canReopen = ((userRole === 'EMPLOYEE' && isMyTicket) || userRole === 'COMPANY_ADMIN') && ticket.status === 'RESOLVED';

  const runAction = async (action) => {
    setSubmitting(true);
    setError('');
    try {
      await action();
      onUpdated();
    } catch (err) {
      setError(err?.response?.data?.message || 'Something went wrong');
    } finally {
      setSubmitting(false);
    }
  };

  const handleClaim = () => runAction(() => claimTicket(ticket.id));
  const handleResolve = () => runAction(() => updateTicketStatus(ticket.id, 'RESOLVED', 'Marked as resolved'));
  const handleClose = () => runAction(() => updateTicketStatus(ticket.id, 'CLOSED', 'Ticket closed'));
  const handleReopen = () => runAction(() => updateTicketStatus(ticket.id, 'IN_PROGRESS', 'Reopened'));

  const handleAddNote = async () => {
    if (!note.trim()) return;
    await runAction(() => addTicketNote(ticket.id, note.trim()));
    setNote('');
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
      <div className="max-h-[90vh] w-full max-w-2xl overflow-y-auto rounded-xl bg-white shadow-xl">
        {/* Header */}
        <div className="sticky top-0 flex items-start justify-between border-b border-slate-100 bg-white p-5">
          <div>
            <p className="text-xs text-slate-400">Ticket #{ticket.id}</p>
            <h2 className="mt-1 text-lg font-semibold text-slate-800">{ticket.title}</h2>
            <div className="mt-2 flex gap-2">
              <StatusBadge status={ticket.status} />
              <PriorityBadge priority={ticket.priority} />
            </div>
          </div>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-600">✕</button>
        </div>

        <div className="space-y-5 p-5">
          {/* Description */}
          <div>
            <p className="text-xs font-semibold uppercase text-slate-400">Description</p>
            <p className="mt-1 whitespace-pre-wrap text-sm text-slate-700">{ticket.description}</p>
          </div>

          <div className="grid grid-cols-2 gap-4 text-sm">
            <div>
              <p className="text-xs font-semibold uppercase text-slate-400">Created By</p>
              <p className="mt-1 text-slate-700">{ticket.createdByName}</p>
            </div>
            <div>
              <p className="text-xs font-semibold uppercase text-slate-400">Assigned To</p>
              <p className="mt-1 text-slate-700">{ticket.assignedToName || '— Unassigned —'}</p>
            </div>
          </div>

          {error && (
            <div className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-600">{error}</div>
          )}

          {/* Action buttons */}
          <div className="flex flex-wrap gap-2">
            {canClaim && (
              <button
                disabled={submitting}
                onClick={handleClaim}
                className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700 disabled:opacity-50"
              >
                Claim Ticket
              </button>
            )}
            {canResolve && (
              <button
                disabled={submitting}
                onClick={handleResolve}
                className="rounded-md bg-emerald-600 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-700 disabled:opacity-50"
              >
                Mark as Resolved
              </button>
            )}
            {canClose && (
              <button
                disabled={submitting}
                onClick={handleClose}
                className="rounded-md bg-slate-700 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-50"
              >
                Close Ticket
              </button>
            )}
            {canReopen && (
              <button
                disabled={submitting}
                onClick={handleReopen}
                className="rounded-md border border-slate-300 px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-50 disabled:opacity-50"
              >
                Reopen
              </button>
            )}
          </div>

          {/* Activity log */}
          <div>
            <p className="mb-2 text-xs font-semibold uppercase text-slate-400">Activity Log</p>
            <div className="space-y-3 border-l-2 border-slate-100 pl-4">
              {ticket.logs?.map((log) => (
                <div key={log.id} className="relative">
                  <div className="absolute -left-[21px] top-1 h-2.5 w-2.5 rounded-full bg-brand-500" />
                  <p className="text-sm font-medium text-slate-700">
                    {log.userName} <span className="font-normal text-slate-400">· {log.action}</span>
                  </p>
                  {log.note && <p className="text-sm text-slate-500">{log.note}</p>}
                  <p className="text-xs text-slate-300">{new Date(log.createdAt).toLocaleString()}</p>
                </div>
              ))}
            </div>
          </div>

          {/* Add note */}
          <div>
            <p className="mb-2 text-xs font-semibold uppercase text-slate-400">Add a Note</p>
            <div className="flex gap-2">
              <input
                value={note}
                onChange={(e) => setNote(e.target.value)}
                placeholder="Write a comment..."
                className="flex-1 rounded-md border border-slate-200 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none"
              />
              <button
                disabled={submitting || !note.trim()}
                onClick={handleAddNote}
                className="rounded-md bg-slate-100 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-200 disabled:opacity-50"
              >
                Send
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}