import axiosInstance from './axiosInstance';

// EN: Core ticket lifecycle API calls / TR: Ana ticket yaşam döngüsü API çağrıları
export const createTicket = (payload) =>
  axiosInstance.post('/tickets', payload).then((res) => res.data);

export const getTicketPool = (page = 0, size = 20) =>
  axiosInstance.get('/tickets/pool', { params: { page, size } }).then((res) => res.data);

export const getMyAssignedTickets = (page = 0, size = 20) =>
  axiosInstance.get('/tickets/my-assigned', { params: { page, size } }).then((res) => res.data);

export const getMyCreatedTickets = (page = 0, size = 20) =>
  axiosInstance.get('/tickets/my-requests', { params: { page, size } }).then((res) => res.data);

export const getAllCompanyTickets = (status, page = 0, size = 20) =>
  axiosInstance.get('/tickets', { params: { status, page, size } }).then((res) => res.data);

export const getTicketById = (id) =>
  axiosInstance.get(`/tickets/${id}`).then((res) => res.data);

export const claimTicket = (id) =>
  axiosInstance.post(`/tickets/${id}/claim`).then((res) => res.data);

export const updateTicketStatus = (id, status, note) =>
  axiosInstance.patch(`/tickets/${id}/status`, { status, note }).then((res) => res.data);

export const addTicketNote = (id, note) =>
  axiosInstance.post(`/tickets/${id}/notes`, { note }).then((res) => res.data);

export const assignTicket = (id, employeeId) =>
  axiosInstance.patch(`/tickets/${id}/assign`, null, { params: { employeeId } }).then((res) => res.data);
