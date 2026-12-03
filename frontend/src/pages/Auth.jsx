import { useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { AnimatePresence, motion } from 'framer-motion';
import { Eye, EyeOff, Lock, Mail, User } from 'lucide-react';
import Logo from '../components/Logo';
import Field from '../components/Field';
import ThemeToggle from '../components/ThemeToggle';
import { useAuth } from '../context/AuthContext';

export default function Auth() {
  const { user, login, register } = useAuth();
  const [mode, setMode] = useState('login');
  const [f, setF] = useState({ name: '', email: '', password: '' });
  const [show, setShow] = useState(false);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');
  if (user) return <Navigate to="/app" replace />;

  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const submit = async (e) => {
    e.preventDefault(); setErr(''); setBusy(true);
    try { await (mode === 'login' ? login(f) : register(f)); } catch (x) { setErr(x.message); setBusy(false); }
  };

  return (
    <div className="min-h-screen grid place-items-center p-4 relative">
      <div className="absolute top-4 right-4"><ThemeToggle /></div>
      <motion.div initial={{ opacity: 0, scale: 0.9, rotateX: 15 }} animate={{ opacity: 1, scale: 1, rotateX: 0 }} transition={{ type: 'spring', damping: 18 }}
        className="glass rounded-[2rem] p-8 w-full max-w-md" style={{ transformPerspective: 900 }}>
        <Link to="/" className="inline-block mb-6"><Logo /></Link>
        <h1 className="text-3xl font-extrabold">{mode === 'login' ? 'Welcome back' : 'Create your vault'}</h1>
        <p className="opacity-60 mt-1 mb-6">{mode === 'login' ? 'Sign in to open your files.' : 'Free to start, with room for your first files.'}</p>
        <form onSubmit={submit} className="space-y-3">
          <AnimatePresence initial={false}>
            {mode === 'register' && (
              <motion.div key="name" initial={{ height: 0, opacity: 0 }} animate={{ height: 'auto', opacity: 1 }} exit={{ height: 0, opacity: 0 }} className="overflow-hidden">
                <Field icon={User} required maxLength={100} placeholder="Full name" value={f.name} onChange={set('name')} />
              </motion.div>
            )}
          </AnimatePresence>
          <Field icon={Mail} type="email" required placeholder="Email address" value={f.email} onChange={set('email')} />
          <Field icon={Lock} type={show ? 'text' : 'password'} required minLength={8} maxLength={72} placeholder="Password (8+ characters)" value={f.password} onChange={set('password')}
            right={<button type="button" onClick={() => setShow(!show)} aria-label="Show password" className="opacity-60 hover:opacity-100">{show ? <EyeOff size={18} /> : <Eye size={18} />}</button>} />
          {err && <motion.p key={err} animate={{ x: [0, -8, 8, -6, 6, 0] }} className="text-sm text-rose-400">{err}</motion.p>}
          <button className="btn-primary w-full !py-3" disabled={busy}>{busy ? 'Please wait…' : mode === 'login' ? 'Sign in' : 'Create account'}</button>
        </form>
        <p className="text-sm text-center mt-6 opacity-70">
          {mode === 'login' ? 'New to CloudVault?' : 'Already have an account?'}{' '}
          <button onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setErr(''); }} className="font-bold text-violet-400 hover:underline">
            {mode === 'login' ? 'Create an account' : 'Sign in'}
          </button>
        </p>
      </motion.div>
    </div>
  );
}
