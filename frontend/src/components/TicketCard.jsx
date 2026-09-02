import StatusBadge from './StatusBadge';
import PriorityBadge from './PriorityBadge';

// EN: Compact card representation of a ticket, used in the pool / list views.
//     Clicking anywhere on the card opens the detail modal via onClick.
// TR: Havuz / liste görünümlerinde kullanılan kompakt ticket kart temsili.
//     Kartın herhangi bir yerine tıklamak onClick üzerinden detay modalını açar.
export default function TicketCard({ ticket, onClick, actionSlot }) {
  return (
    <div
      onClick={onClick}
      className="cursor-pointer rounded-lg border border-slate-200 bg-white p-4 shadow-sm transition hover:shadow-md"
    >
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0 flex-1">
          <p className="truncate font-semibold text-slate-800">{ticket.title}</p>
          <p className="mt-1 line-clamp-2 text-sm text-slate-500">{ticket.description}</p>
        </div>
        {actionSlot && <div onClick={(e) => e.stopPropagation()}>{actionSlot}</div>}
      </div>

      <div className="mt-3 flex flex-wrap items-center gap-2 text-xs text-slate-400">
        <StatusBadge status={ticket.status} />
        <PriorityBadge priority={ticket.priority} />
        <span>#{ticket.id}</span>
        <span>· {new Date(ticket.createdAt).toLocaleDateString()}</span>
        {ticket.assignedToName && <span>· Assigned: {ticket.assignedToName}</span>}
        {ticket.createdByName && <span>· By: {ticket.createdByName}</span>}
      </div>
    </div>
  );
}
