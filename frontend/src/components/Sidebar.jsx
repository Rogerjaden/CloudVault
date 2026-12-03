import { AnimatePresence, motion } from 'framer-motion';
import { FolderPlus, Home, LogOut, UploadCloud, Users } from 'lucide-react';
import Logo from './Logo';
import StorageBar from './StorageBar';
import { useAuth } from '../context/AuthContext';

export default function Sidebar({ open, onClose, onNew, onUpload, onHome, onShared, activeSection = 'vault' }) {
  const { user, logout } = useAuth();
  const go = (fn) => () => { fn(); onClose(); };
  return (
    <>
      <AnimatePresence>
        {open && <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} exit={{ opacity: 0 }} onClick={onClose} className="fixed inset-0 z-30 bg-black/50 md:hidden" />}
      </AnimatePresence>
      <aside className={`fixed md:static inset-y-0 left-0 z-40 w-72 shrink-0 glass !rounded-none md:!rounded-3xl md:m-3 p-5 flex flex-col gap-6 transition-transform duration-300 ${open ? '' : '-translate-x-full'} md:translate-x-0`}>
        <Logo />
        <div className="space-y-2">
          <button onClick={go(onUpload)} className="btn-primary w-full"><UploadCloud size={18} /> Upload files</button>
          <button onClick={go(onNew)} className="btn-ghost w-full glass"><FolderPlus size={18} /> New folder</button>
        </div>
        <nav className="space-y-1">
          <button onClick={go(onHome)} className={`w-full flex items-center gap-3 px-4 py-2.5 rounded-xl font-semibold transition ${activeSection === 'vault' ? 'bg-violet-500/15 text-violet-500 dark:text-violet-300' : 'opacity-70 hover:opacity-100 hover:bg-black/5 dark:hover:bg-white/5'}`}>
            <Home size={18} /> My Vault
          </button>
          <button onClick={go(onShared)} className={`w-full flex items-center gap-3 px-4 py-2.5 rounded-xl font-semibold transition ${activeSection === 'shared' ? 'bg-violet-500/15 text-violet-500 dark:text-violet-300' : 'opacity-70 hover:opacity-100 hover:bg-black/5 dark:hover:bg-white/5'}`}>
            <Users size={18} /> Shared with me
          </button>
        </nav>
        <div className="mt-auto space-y-4">
          <StorageBar used={user?.storageUsedBytes} quota={user?.storageQuotaBytes} />
          <div className="flex items-center gap-3">
            <div className="grid place-items-center w-10 h-10 rounded-full bg-gradient-to-br from-indigo-500 to-fuchsia-500 text-white font-bold shrink-0">{user?.name?.[0]?.toUpperCase()}</div>
            <div className="min-w-0 flex-1"><p className="font-semibold truncate">{user?.name}</p><p className="text-xs opacity-60 truncate">{user?.email}</p></div>
            <button onClick={logout} aria-label="Sign out" className="btn-ghost !p-2 rounded-lg"><LogOut size={18} /></button>
          </div>
        </div>
      </aside>
    </>
  );
}
