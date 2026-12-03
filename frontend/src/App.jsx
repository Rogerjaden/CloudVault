import { AnimatePresence } from 'framer-motion';
import { Routes, Route, Navigate, useLocation } from 'react-router-dom';
import Background from './components/Background';
import PageTransition from './components/PageTransition';
import Loader from './components/Loader';
import { useAuth } from './context/AuthContext';
import Landing from './pages/Landing';
import Auth from './pages/Auth';
import Dashboard from './pages/Dashboard';
import SharedFile from './pages/SharedFile';

function Guard({ children }) {
  const { user, loading } = useAuth();
  if (loading) return <Loader />;
  return user ? children : <Navigate to="/auth" replace />;
}

export default function App() {
  const loc = useLocation();
  const page = (el) => <PageTransition>{el}</PageTransition>;
  return (
    <>
      <Background />
      <AnimatePresence mode="wait">
        <Routes location={loc} key={loc.pathname}>
          <Route path="/" element={page(<Landing />)} />
          <Route path="/auth" element={page(<Auth />)} />
          <Route path="/app" element={<Guard>{page(<Dashboard />)}</Guard>} />
          <Route path="/s/:token" element={page(<SharedFile />)} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AnimatePresence>
    </>
  );
}
