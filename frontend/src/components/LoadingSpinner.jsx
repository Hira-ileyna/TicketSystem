// EN: Simple centered loading spinner used while data is fetching / TR: Veri yüklenirken kullanılan basit ortalı yükleme animasyonu
export default function LoadingSpinner({ label = 'Loading...' }) {
  return (
    <div className="flex flex-col items-center justify-center py-16 text-slate-400">
      <div className="h-8 w-8 animate-spin rounded-full border-4 border-brand-500 border-t-transparent" />
      <p className="mt-3 text-sm">{label}</p>
    </div>
  );
}
