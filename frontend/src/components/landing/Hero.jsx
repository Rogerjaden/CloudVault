import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { ArrowRight, ShieldCheck } from 'lucide-react';
import HeroVisual from './HeroVisual';

const lines = ['Your files,', 'floating in', 'the cloud.'];

export default function Hero() {
  return (
    <section className="max-w-6xl mx-auto px-5 pt-36 pb-24 grid lg:grid-cols-2 gap-12 items-center min-h-screen">
      <div>
        <h1 className="text-5xl sm:text-6xl xl:text-7xl font-extrabold leading-[1.05] tracking-tight">
          {lines.map((l, li) => (
            <span key={li} className={`block ${li === 2 ? 'gradient-text' : ''}`}>
              {[...l].map((c, i) => (
                <motion.span key={i} className="inline-block whitespace-pre" initial={{ opacity: 0, y: 50, rotateX: -90 }} animate={{ opacity: 1, y: 0, rotateX: 0 }}
                  transition={{ delay: 0.3 + li * 0.3 + i * 0.03, type: 'spring', damping: 14 }}>{c}</motion.span>
              ))}
            </span>
          ))}
        </h1>
        <motion.p initial={{ opacity: 0 }} animate={{ opacity: 1 }} transition={{ delay: 1.4 }} className="mt-6 text-lg opacity-70 max-w-md">
          Upload anything, sort it into folders, and share it with a link or an email. Private by default, with 5 GB free.
        </motion.p>
        <motion.div initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 1.6 }} className="mt-8 flex flex-wrap gap-3 items-center">
          <Link to="/auth" className="btn-primary !px-7 !py-3.5 text-lg group">Create your vault <ArrowRight size={20} className="transition group-hover:translate-x-1" /></Link>
          <span className="flex items-center gap-2 text-sm opacity-70"><ShieldCheck size={18} className="text-emerald-400" /> Protected by JWT sign-in</span>
        </motion.div>
      </div>
      <HeroVisual />
    </section>
  );
}
