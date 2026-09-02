// EN: Small colored badge for a ticket's priority / TR: Ticket önceliği için küçük renkli rozet
export default function PriorityBadge({ priority }) {
  return <span className={`badge badge-${priority?.toLowerCase()}`}>{priority}</span>;
}
