import { useEffect } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { Download, Eye, FolderOpen, Pencil, Share2, Trash2 } from 'lucide-react';

const folderActs = [['open', 'Open', FolderOpen], ['rename', 'Rename', Pencil], ['delete', 'Delete', Trash2]];
const fileActs = [['preview', 'Preview', Eye], ['download', 'Download', Download], ['share', 'Share', Share2], ['rename', 'Rename', Pencil], ['delete', 'Delete', Trash2]];

export default function ContextMenu({ menu, onClose, onAction }) {
  useEffect(() => {
    if (!menu) return;
    const k = (e) => e.key === 'Escape' && onClose();
    window.addEventListener('click', onClose);
    window.addEventListener('keydown', k);
    window.addEventListener('scroll', onClose, true);
    return () => { window.removeEventListener('click', onClose); window.removeEventListener('keydown', k); window.removeEventListener('scroll', onClose, true); };
  }, [menu, onClose]);

  return (
    <AnimatePresence>
      {menu && (
        <motion.div key="ctx" initial={{ opacity: 0, scale: 0.9 }} animate={{ opacity: 1, scale: 1 }} exit={{ opacity: 0, scale: 0.9 }} transition={{ duration: 0.12 }}
          style={{ left: Math.min(menu.x, innerWidth - 200), top: Math.min(menu.y, innerHeight - 240) }}
          className="fixed z-[60] w-48 glass !bg-white/90 dark:!bg-slate-900/85 rounded-2xl p-1.5 origin-top-left">
          {(menu.isFolder ? folderActs : fileActs).map(([id, label, Icon]) => (
            <button key={id} onClick={() => { onAction(id, menu); onClose(); }}
              className={`w-full flex items-center gap-3 px-3 py-2 rounded-xl text-sm font-medium hover:bg-violet-500/15 ${id === 'delete' ? 'text-rose-400' : ''}`}>
              <Icon size={16} />{label}
            </button>
          ))}
        </motion.div>
      )}
    </AnimatePresence>
  );
}
