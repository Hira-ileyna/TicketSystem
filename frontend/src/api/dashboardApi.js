import axiosInstance from './axiosInstance';

// EN: Company analytics dashboard API calls / TR: Firma analitik dashboard API çağrıları
export const getDashboardMetrics = () =>
  axiosInstance.get('/dashboard/metrics').then((res) => res.data);
