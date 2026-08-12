import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Navbar from './components/Navbar';
import RequireRole from './components/RequireRole';
import EventsListPage from './pages/EventsListPage';
import EventDetailPage from './pages/EventDetailPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import CheckoutPage from './pages/CheckoutPage';
import MyTicketsPage from './pages/MyTicketsPage';
import SharedTicketPage from './pages/SharedTicketPage';
import OrganizerDashboardPage from './pages/OrganizerDashboardPage';
import GatePage from './pages/GatePage';
export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Navbar />
        <main>
          <Routes>
            <Route path="/" element={<EventsListPage />} />
            <Route path="/events/:id" element={<EventDetailPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/share/:codigo" element={<SharedTicketPage />} />
            <Route
              path="/checkout/:id"
              element={
                <RequireRole role="CUSTOMER">
                  <CheckoutPage />
                </RequireRole>
              }
            />
            <Route
              path="/tickets"
              element={
                <RequireRole role="CUSTOMER">
                  <MyTicketsPage />
                </RequireRole>
              }
            />
            <Route
              path="/organizer"
              element={
                <RequireRole role="ORGANIZER">
                  <OrganizerDashboardPage />
                </RequireRole>
              }
            />
            <Route
              path="/gate"
              element={
                <RequireRole role="GATE">
                  <GatePage />
                </RequireRole>
              }
            />
          </Routes>
        </main>
        <footer className="site-footer">
          <p>Plataforma de Eventos e Ingressos — desafio técnico</p>
        </footer>
      </BrowserRouter>
    </AuthProvider>
  );
}
