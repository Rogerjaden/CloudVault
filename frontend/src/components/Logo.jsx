import { Cloud } from 'lucide-react';
import { motion } from 'framer-motion';

export default function Logo() {
  return (
    <div className="flex items-center gap-2.5 font-extrabold text-xl">
      <motion.div whileHover={{ rotate: 15, scale: 1.1 }} className="grid place-items-center w-9 h-9 rounded-xl bg-gradient-to-br from-indigo-500 to-fuchsia-500 text-white shadow-lg shadow-violet-500/40">
        <Cloud size={20} />
      </motion.div>
      CloudVault
    </div>
  );
}
