import { motion } from 'framer-motion';
import { CloudUpload } from 'lucide-react';

export default function EmptyState({ searching }) {
  return (
    <div className="grid place-items-center text-center py-24">
      <motion.div animate={{ y: [0, -14, 0] }} transition={{ repeat: Infinity, duration: 3, ease: 'easeInOut' }}
        className="grid place-items-center w-24 h-24 rounded-[2rem] bg-gradient-to-br from-indigo-500/30 to-fuchsia-500/30 text-violet-400 mb-5">
        <CloudUpload size={48} />
      </motion.div>
      <h3 className="text-xl font-bold">{searching ? 'Nothing matches that search' : 'This folder is empty'}</h3>
      <p className="opacity-60 mt-1 max-w-xs">{searching ? 'Try a different name.' : 'Drag files anywhere on this page, or press U to pick them.'}</p>
    </div>
  );
}
