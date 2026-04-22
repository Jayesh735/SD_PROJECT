import axios from 'axios';

const API_BASE = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

api.interceptors.response.use(
  (res) => res.data,
  (err) => {
    const message = err.response?.data?.message || err.message || 'Network error';
    return Promise.reject(new Error(message));
  }
);

export const movieApi = {
  getNowShowing: ()               => api.get('/movies/now-showing'),
  getUpcoming:   ()               => api.get('/movies/upcoming'),
  getMovie:      (id)             => api.get(`/movies/${id}`),
  getShows:      (id, date, city) => api.get(`/movies/${id}/shows`, { params: { date, city } }),
  search:        (q)              => api.get('/movies/search', { params: { q } }),
};

export const seatApi = {
  getShowSeats: (showId, sessionId) => api.get(`/seats/show/${showId}`, { params: { sessionId } }),
  lockSeats:    (data)              => api.post('/seats/lock', data),
  releaseSeats: (sessionId)         => api.delete(`/seats/lock/${sessionId}`),
};

export const bookingApi = {
  initiate:       (data)    => api.post('/bookings/initiate', data),
  processPayment: (data)    => api.post('/bookings/payment', data),
  getBooking:     (id)      => api.get(`/bookings/${id}`),
  getByRef:       (ref)     => api.get(`/bookings/ref/${ref}`),
  getUserBookings:(userId)  => api.get(`/bookings/user/${userId}`),
  cancel:         (id, sid) => api.delete(`/bookings/${id}`, { params: { sessionId: sid } }),
};

export const userApi = {
  register: (data) => api.post('/users/register', data),
  login:    (data) => api.post('/users/login', data),
  getUser:  (id)   => api.get(`/users/${id}`),
};

export const theatreApi = {
  getAll:    ()   => api.get('/theatres'),
  getCities: ()   => api.get('/theatres/cities'),
  getScreens:(id) => api.get(`/theatres/${id}/screens`),
};

export const adminApi = {
  getDashboard: ()           => api.get('/admin/dashboard'),
  // Movies
  getMovies:    ()           => api.get('/admin/movies'),
  createMovie:  (data)       => api.post('/admin/movies', data),
  updateMovie:  (id, data)   => api.put(`/admin/movies/${id}`, data),
  deleteMovie:  (id)         => api.delete(`/admin/movies/${id}`),
  // Theatres
  getTheatres:  ()           => api.get('/admin/theatres'),
  createTheatre:(data)       => api.post('/admin/theatres', data),
  updateTheatre:(id, data)   => api.put(`/admin/theatres/${id}`, data),
  deleteTheatre:(id)         => api.delete(`/admin/theatres/${id}`),
  // Screens
  getScreens:   ()           => api.get('/admin/screens'),
  createScreen: (data)       => api.post('/admin/screens', data),
  deleteScreen: (id)         => api.delete(`/admin/screens/${id}`),
  // Shows
  getShows:         ()             => api.get('/admin/shows'),
  createShow:       (data)         => api.post('/admin/shows', data),
  updateShowStatus: (id, status)   => api.put(`/admin/shows/${id}/status`, { status }),
  deleteShow:       (id)           => api.delete(`/admin/shows/${id}`),
  // Users
  getUsers:     ()           => api.get('/admin/users'),
  createUser:   (data)       => api.post('/admin/users', data),
  updateUser:   (id, data)   => api.put(`/admin/users/${id}`, data),
  updateUserRole:(id, role)  => api.put(`/admin/users/${id}/role`, { role }),
  deleteUser:   (id)         => api.delete(`/admin/users/${id}`),
  // Bookings
  getBookings:  ()           => api.get('/admin/bookings'),
};

export default api;
