import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import Logo from '../Logo';
import ThemeToggle from '../ThemeToggle';
import { useAuth } from '../../context/AuthContext';

export default function Navbar() {
  const { user } = useAuth();
  return (
    <motion.nav initial={{ y: -80, opacity: 0 }} animate={{ y: 0, opacity: 1 }} transition={{ type: 'spring', damping: 18 }}
      className="fixed top-4 inset-x-4 z-50 max-w-6xl mx-auto glass rounded-2xl px-5 py-3 flex items-center justify-between">
      <Link to="/"><Logo /></Link>
      <div className="flex items-center gap-2">
        <ThemeToggle />
        {user ? <Link to="/app" className="btn-primary">Open vault</Link> : (
          <>
            <Link to="/auth" className="btn-ghost hidden sm:inline-flex">Sign in</Link>
            <Link to="/auth" className="btn-primary">Get started</Link>
          </>
        )}
      </div>
    </motion.nav>
  );
}
