import axiosInstance from './axiosInstance';

// EN: COMPANY_ADMIN staff/customer management API calls / TR: COMPANY_ADMIN personel/müşteri yönetimi API çağrıları
export const getCompanyUsers = (role) =>
  axiosInstance.get('/users', { params: role ? { role } : {} }).then((res) => res.data);

export const createUser = (payload) =>
  axiosInstance.post('/users', payload).then((res) => res.data);

export const setUserActiveStatus = (id, active) =>
  axiosInstance.patch(`/users/${id}/status`, null, { params: { active } }).then((res) => res.data);
