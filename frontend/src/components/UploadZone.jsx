import { useEffect, useRef, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { Check, UploadCloud } from 'lucide-react';

// Full-screen drop overlay + upload progress tray
export default function UploadZone({ uploads, onFiles }) {
  const [drag, setDrag] = useState(false);
  const cb = useRef(onFiles);
  cb.current = onFiles;

  useEffect(() => {
    let n = 0;
    const has = (e) => e.dataTransfer?.types?.includes('Files');
    const on = {
      dragenter: (e) => has(e) && (n++, setDrag(true)),
      dragleave: (e) => has(e) && --n <= 0 && ((n = 0), setDrag(false)),
      dragover: (e) => has(e) && e.preventDefault(),
      drop: (e) => { if (!has(e)) return; e.preventDefault(); n = 0; setDrag(false); cb.current(e.dataTransfer.files); },
    };
    Object.entries(on).forEach(([k, f]) => window.addEventListener(k, f));
    return () => Object.entries(on).forEach(([k, f]) => window.removeEventListener(k, f));
  }, []);

  return (
    <>
      <AnimatePresence>
        {drag && (
          <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} exit={{ opacity: 0 }} className="fixed inset-0 z-[80] grid place-items-center bg-violet-950/70 backdrop-blur-md p-6">
            <div className="w-full h-full max-w-3xl max-h-[28rem] rounded-[2rem] border-2 border-dashed border-violet-300/70 grid place-items-center text-white">
              <div className="text-center">
                <motion.div animate={{ y: [0, -16, 0] }} transition={{ repeat: Infinity, duration: 1.2 }} className="inline-block"><UploadCloud size={72} /></motion.div>
                <p className="text-2xl font-bold mt-3">Drop to upload</p>
              </div>
            </div>
          </motion.div>
        )}
      </AnimatePresence>
      <div className="fixed bottom-4 left-4 z-[85] w-72 space-y-2 pointer-events-none md:left-80">
        <AnimatePresence>
          {uploads.map((u) => (
            <motion.div key={u.id} layout initial={{ opacity: 0, x: -60 }} animate={{ opacity: 1, x: 0 }} exit={{ opacity: 0, x: -60 }} className="glass !bg-white/85 dark:!bg-slate-900/80 rounded-2xl p-3">
              <div className="flex items-center gap-2 text-sm font-semibold">
                <span className="truncate flex-1">{u.name}</span>
                {u.done ? <Check size={16} className="text-emerald-400" /> : <span className={u.error ? 'text-rose-400' : 'opacity-60'}>{u.error ? 'Failed' : `${u.pct}%`}</span>}
              </div>
              <div className="h-1.5 mt-2 rounded-full bg-black/10 dark:bg-white/10 overflow-hidden">
                <motion.div animate={{ width: `${u.pct}%` }} className={`h-full rounded-full ${u.error ? 'bg-rose-500' : 'bg-gradient-to-r from-cyan-400 to-fuchsia-500'}`} />
              </div>
            </motion.div>
          ))}
        </AnimatePresence>
      </div>
    </>
  );
}
