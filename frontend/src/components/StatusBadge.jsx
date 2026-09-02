// EN: Small colored badge for a ticket's status / TR: Ticket durumu için küçük renkli rozet
export default function StatusBadge({ status }) {
  const label = status?.replace('_', ' ') ?? '';
  return <span className={`badge badge-${status?.toLowerCase()}`}>{label}</span>;
}
