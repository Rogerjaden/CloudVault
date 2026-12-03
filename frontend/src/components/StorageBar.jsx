import { motion } from 'framer-motion';
import { fmtSize } from '../utils/format';

export default function StorageBar({ used = 0, quota = 1 }) {
  const pct = Math.min(100, (used / quota) * 100);
  return (
    <div className="glass rounded-2xl p-4">
      <div className="flex justify-between text-sm font-semibold mb-2"><span>Storage</span><span>{pct.toFixed(1)}%</span></div>
      <div className="h-2.5 rounded-full bg-black/10 dark:bg-white/10 overflow-hidden">
        <motion.div initial={{ width: 0 }} animate={{ width: `${Math.max(pct, 1.5)}%` }} transition={{ duration: 1.2, ease: 'easeOut' }}
          className={`h-full rounded-full ${pct > 85 ? 'bg-gradient-to-r from-orange-400 to-rose-500' : 'bg-gradient-to-r from-cyan-400 via-indigo-500 to-fuchsia-500'}`} />
      </div>
      <p className="text-xs opacity-60 mt-2">{fmtSize(used)} of {fmtSize(quota)} used</p>
    </div>
  );
}
