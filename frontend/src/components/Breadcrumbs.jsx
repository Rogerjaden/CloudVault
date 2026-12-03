import { motion } from 'framer-motion';
import { ChevronRight } from 'lucide-react';

export default function Breadcrumbs({ path, onGo }) {
  return (
    <nav className="flex items-center flex-wrap gap-1 mb-6 text-lg font-bold">
      {path.map((p, i) => (
        <motion.span key={p.id ?? 'root'} initial={{ opacity: 0, x: -10 }} animate={{ opacity: 1, x: 0 }} className="flex items-center gap-1">
          {i > 0 && <ChevronRight size={18} className="opacity-40" />}
          <button onClick={() => onGo(i)} disabled={i === path.length - 1}
            className={i === path.length - 1 ? 'gradient-text' : 'opacity-60 hover:opacity-100 hover:text-violet-400 transition'}>{p.name}</button>
        </motion.span>
      ))}
    </nav>
  );
}
