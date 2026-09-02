import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

// EN: Route guard - redirects to /login if not authenticated, and to a safe default
//     page if the user's role is not among the ones allowed for this route.
// TR: Rota koruyucu - kimliği doğrulanmamışsa /login'e, kullanıcının rolü bu rota için
//     izin verilen roller arasında değilse güvenli bir varsayılan sayfaya yönlendirir.
export default function ProtectedRoute({ children, allowedRoles }) {
  const { user, isAuthenticated } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to="/" replace />;
  }

  return children;
}
