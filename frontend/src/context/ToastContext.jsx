import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { AlertCircle, CheckCircle2 } from 'lucide-react';

const Ctx = createContext();
export const useToast = () => useContext(Ctx);

export function ToastProvider({ children }) {
  const [list, setList] = useState([]);
  const push = useCallback((msg, type = 'ok') => {
    const id = Math.random();
    setList((l) => [...l, { id, msg, type }]);
    setTimeout(() => setList((l) => l.filter((t) => t.id !== id)), 3500);
  }, []);

  useEffect(() => {
    const f = () => push('Session expired. Sign in again to continue.', 'err');
    window.addEventListener('auth:expired', f);
    return () => window.removeEventListener('auth:expired', f);
  }, [push]);

  return (
    <Ctx.Provider value={push}>
      {children}
      <div className="fixed bottom-4 right-4 z-[100] flex flex-col gap-2">
        <AnimatePresence>
          {list.map((t) => (
            <motion.div key={t.id} layout initial={{ opacity: 0, x: 80, scale: 0.8 }} animate={{ opacity: 1, x: 0, scale: 1 }}
              exit={{ opacity: 0, x: 80 }} className="glass rounded-xl px-4 py-3 flex items-center gap-2 text-sm max-w-xs">
              {t.type === 'err' ? <AlertCircle className="text-rose-400 shrink-0" size={18} /> : <CheckCircle2 className="text-emerald-400 shrink-0" size={18} />}
              {t.msg}
            </motion.div>
          ))}
        </AnimatePresence>
      </div>
    </Ctx.Provider>
  );
}
