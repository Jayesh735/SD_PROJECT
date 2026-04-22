import React from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AppProvider } from './context/AppContext';
import Navbar from './components/layout/Navbar';
import Toast from './components/layout/Toast';
import HomePage from './pages/HomePage';
import MoviesPage from './pages/MoviesPage';
import SearchPage from './pages/SearchPage';
import MovieDetailPage from './pages/MovieDetailPage';
import SeatSelectionPage from './pages/SeatSelectionPage';
import AuthPage from './pages/AuthPage';
import MyBookingsPage from './pages/MyBookingsPage';
import AdminPage from './pages/AdminPage';
import './index.css';

function Layout({ children }) {
  return <><Navbar /><Toast />{children}</>;
}

export default function App() {
  return (
    <AppProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/admin/*" element={<Layout><AdminPage /></Layout>} />
          <Route path="/" element={<Layout><HomePage /></Layout>} />
          <Route path="/movies" element={<Layout><MoviesPage /></Layout>} />
          <Route path="/search" element={<Layout><SearchPage /></Layout>} />
          <Route path="/movie/:id" element={<Layout><MovieDetailPage /></Layout>} />
          <Route path="/show/:showId/seats" element={<Layout><SeatSelectionPage /></Layout>} />
          <Route path="/login" element={<Layout><AuthPage mode="login" /></Layout>} />
          <Route path="/register" element={<Layout><AuthPage mode="register" /></Layout>} />
          <Route path="/my-bookings" element={<Layout><MyBookingsPage /></Layout>} />
        </Routes>
      </BrowserRouter>
    </AppProvider>
  );
}
