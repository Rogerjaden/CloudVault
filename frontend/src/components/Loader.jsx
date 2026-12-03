import { motion } from 'framer-motion';

export default function Loader() {
  return (
    <div className="min-h-screen grid place-items-center">
      <motion.div animate={{ rotate: 360 }} transition={{ repeat: Infinity, duration: 0.9, ease: 'linear' }}
        className="w-12 h-12 rounded-full border-4 border-violet-500/20 border-t-violet-500" />
    </div>
  );
}
