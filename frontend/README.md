# Support Ticket Frontend (React + Vite + Tailwind)

## EN: Setup / TR: Kurulum

```bash
cd frontend
npm install
cp .env.example .env   # edit VITE_API_BASE_URL if needed
npm run dev
```

App runs at http://localhost:5173

## Role-based routing / Rol bazlı yönlendirme
- **SUPER_ADMIN** → `/companies` (tenant management)
- **COMPANY_ADMIN** → `/` (dashboard), `/tickets`, `/staff`
- **EMPLOYEE** → `/` (ticket pool), `/my-tickets`
- **CUSTOMER** → `/` (my requests), `/new-ticket`

`ProtectedRoute` (src/components/ProtectedRoute.jsx) guards each route by role.
`AuthContext` (src/context/AuthContext.jsx) stores the JWT + user info in localStorage.
`axiosInstance` (src/api/axiosInstance.js) auto-attaches the Bearer token and redirects
to `/login` on 401/403 responses.
