import { motion } from 'framer-motion';
import { LayoutGrid, List, Menu, Search } from 'lucide-react';
import ThemeToggle from './ThemeToggle';

export default function Toolbar({ q, setQ, view, setView, onMenu, searchRef }) {
  return (
    <header className="flex items-center gap-3 p-4 md:px-8 md:pt-6">
      <button onClick={onMenu} aria-label="Open menu" className="btn-ghost !p-2.5 md:hidden"><Menu size={20} /></button>
      <label className="relative flex-1 max-w-xl">
        <Search size={18} className="absolute left-4 top-1/2 -translate-y-1/2 opacity-50" />
        <input ref={searchRef} value={q} onChange={(e) => setQ(e.target.value)} placeholder="Search files and folders   ( / )" className="input !pl-11 glass" />
      </label>
      <div className="relative flex glass rounded-xl p-1 ml-auto">
        {[['grid', LayoutGrid], ['list', List]].map(([id, Icon]) => (
          <button key={id} onClick={() => setView(id)} aria-label={`${id} view`} className="relative p-2 rounded-lg">
            {view === id && <motion.span layoutId="viewPill" className="absolute inset-0 rounded-lg bg-gradient-to-br from-indigo-500 to-fuchsia-500" />}
            <Icon size={18} className={`relative ${view === id ? 'text-white' : ''}`} />
          </button>
        ))}
      </div>
      <ThemeToggle />
    </header>
  );
}
