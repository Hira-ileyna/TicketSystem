import axios from 'axios';

// EN: Central Axios instance. Automatically attaches the JWT Bearer token to every
//     request and redirects to /login on 401/403 responses (expired/invalid token).
// TR: Merkezi Axios örneği. Her isteğe otomatik olarak JWT Bearer token ekler ve
//     401/403 yanıtlarında (süresi dolmuş/geçersiz token) /login sayfasına yönlendirir.

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const axiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// EN: Request interceptor - inject Authorization header / TR: İstek interceptor'ı - Authorization header ekler
axiosInstance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// EN: Response interceptor - handle auth errors globally / TR: Yanıt interceptor'ı - kimlik doğrulama hatalarını global olarak yönetir
axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error?.response?.status;
    if (status === 401 || status === 403) {
      // EN: Token expired/invalid or insufficient permissions - clear session and redirect
      // TR: Token süresi doldu/geçersiz veya yetki yetersiz - oturumu temizle ve yönlendir
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default axiosInstance;
