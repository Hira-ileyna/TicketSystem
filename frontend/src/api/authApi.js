import axiosInstance from './axiosInstance';

// EN: Authentication API calls / TR: Kimlik doğrulama API çağrıları
export const login = (email, password) =>
  axiosInstance.post('/auth/login', { email, password }).then((res) => res.data);
