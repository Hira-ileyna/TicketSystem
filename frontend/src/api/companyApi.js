import axiosInstance from './axiosInstance';

// EN: SUPER_ADMIN tenant (company) management API calls / TR: SUPER_ADMIN kiracı (firma) yönetimi API çağrıları
export const getAllCompanies = () =>
  axiosInstance.get('/companies').then((res) => res.data);

export const createCompany = (payload) =>
  axiosInstance.post('/companies', payload).then((res) => res.data);

export const setCompanyActiveStatus = (id, active) =>
  axiosInstance.patch(`/companies/${id}/status`, null, { params: { active } }).then((res) => res.data);
