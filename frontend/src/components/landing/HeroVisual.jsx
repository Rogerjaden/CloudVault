import { motion } from 'framer-motion';
import FileIcon from '../FileIcon';
import Tilt from '../Tilt';

const cards = [
  ['pdf', 'Q4-report.pdf', '2.4 MB', 'top-0 left-4'],
  ['image', 'Holiday.jpg', '8.1 MB', 'top-28 right-0'],
  ['archive', 'design-assets.zip', '46 MB', 'bottom-24 left-0'],
  ['video', 'Launch.mp4', '120 MB', 'bottom-2 right-10'],
];

export default function HeroVisual() {
  return (
    <div className="relative h-[26rem] w-full max-w-md mx-auto">
      <motion.div animate={{ scale: [1, 1.15, 1] }} transition={{ duration: 6, repeat: Infinity }} className="absolute inset-8 rounded-full bg-gradient-to-br from-indigo-500/40 to-fuchsia-500/40 blur-3xl" />
      {cards.map(([t, n, s, pos], i) => (
        <motion.div key={n} className={`absolute ${pos}`} initial={{ opacity: 0, scale: 0.6 }} animate={{ opacity: 1, scale: 1, y: [0, -14, 0] }}
          transition={{ opacity: { delay: 0.8 + i * 0.15 }, scale: { delay: 0.8 + i * 0.15, type: 'spring' }, y: { duration: 4 + i, repeat: Infinity, delay: i * 0.5, ease: 'easeInOut' } }}>
          <Tilt max={14} className="glass rounded-2xl p-3 pr-6 flex items-center gap-3 w-60">
            <FileIcon type={t} size={42} />
            <div><p className="font-semibold text-sm">{n}</p><p className="text-xs opacity-60">{s}</p></div>
          </Tilt>
        </motion.div>
      ))}
    </div>
  );
}
