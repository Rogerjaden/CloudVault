import { useEffect } from 'react';
import { motion, useMotionValue, useSpring } from 'framer-motion';

const orbs = [
  { c: 'bg-indigo-500', s: 'w-[38rem] h-[38rem]', p: '-top-40 -left-40', x: [0, 90, 0], y: [0, 60, 0], d: 18 },
  { c: 'bg-fuchsia-500', s: 'w-[32rem] h-[32rem]', p: 'top-1/3 -right-40', x: [0, -90, 0], y: [0, 80, 0], d: 22 },
  { c: 'bg-cyan-400', s: 'w-[28rem] h-[28rem]', p: '-bottom-40 left-1/4', x: [0, 70, 0], y: [0, -70, 0], d: 20 },
];

export default function Background() {
  const x = useMotionValue(-400), y = useMotionValue(-400);
  const sx = useSpring(x, { stiffness: 70, damping: 18 }), sy = useSpring(y, { stiffness: 70, damping: 18 });
  useEffect(() => {
    const m = (e) => { x.set(e.clientX - 150); y.set(e.clientY - 150); };
    window.addEventListener('mousemove', m);
    return () => window.removeEventListener('mousemove', m);
  }, [x, y]);

  return (
    <div className="fixed inset-0 -z-10 overflow-hidden pointer-events-none">
      {orbs.map((o, i) => (
        <motion.div key={i} animate={{ x: o.x, y: o.y }} transition={{ duration: o.d, repeat: Infinity, ease: 'easeInOut' }}
          className={`absolute rounded-full blur-[120px] opacity-25 dark:opacity-35 ${o.c} ${o.s} ${o.p}`} />
      ))}
      <div className="absolute inset-0 opacity-[.06] [background-image:linear-gradient(currentColor_1px,transparent_1px),linear-gradient(90deg,currentColor_1px,transparent_1px)] [background-size:56px_56px]" />
      <motion.div style={{ x: sx, y: sy }} className="absolute w-[300px] h-[300px] rounded-full bg-violet-500/20 blur-3xl" />
      {Array.from({ length: 20 }).map((_, i) => (
        <motion.span key={i} className="absolute w-1 h-1 rounded-full bg-violet-400/70" style={{ left: `${(i * 53) % 100}%`, top: `${(i * 37) % 100}%` }}
          animate={{ y: [0, -50, 0], opacity: [0.1, 0.9, 0.1] }} transition={{ duration: 4 + (i % 5), repeat: Infinity, delay: i * 0.3 }} />
      ))}
    </div>
  );
}
