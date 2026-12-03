import { useMemo } from 'react';
import { AnimatePresence, motion } from 'framer-motion';

const colors = ['#818cf8', '#a78bfa', '#e879f9', '#22d3ee', '#34d399', '#fbbf24'];

export default function Confetti({ show }) {
  const parts = useMemo(() => (show ? Array.from({ length: 70 }, () => ({ a: Math.random() * Math.PI * 2, r: 180 + Math.random() * 380, rot: Math.random() * 720, d: 1.5 + Math.random() })) : []), [show]);
  return (
    <AnimatePresence>
      {show && (
        <div className="fixed inset-0 pointer-events-none z-[90] overflow-hidden">
          {parts.map((p, i) => (
            <motion.span key={i} initial={{ x: 0, y: 0, opacity: 1, scale: 1 }}
              animate={{ x: Math.cos(p.a) * p.r, y: Math.sin(p.a) * p.r + 260, opacity: 0, rotate: p.rot, scale: 0.4 }}
              transition={{ duration: p.d, ease: 'easeOut' }} className="absolute left-1/2 top-1/2 w-2 h-3 rounded-sm" style={{ background: colors[i % 6] }} />
          ))}
        </div>
      )}
    </AnimatePresence>
  );
}
