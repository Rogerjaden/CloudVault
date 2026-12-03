import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import Logo from '../Logo';

export default function Footer() {
  return (
    <footer className="max-w-6xl mx-auto px-5 pb-10">
      <motion.div initial={{ opacity: 0, y: 40 }} whileInView={{ opacity: 1, y: 0 }} viewport={{ once: true }}
        className="glass rounded-[2rem] p-10 md:p-14 text-center bg-gradient-to-br from-indigo-500/20 to-fuchsia-500/20">
        <h2 className="text-3xl md:text-5xl font-extrabold">Ready to clear your desktop?</h2>
        <p className="opacity-70 mt-3">Your 5 GB vault is one sign-up away.</p>
        <Link to="/auth" className="btn-primary !px-8 !py-3.5 text-lg mt-7">Get started free</Link>
      </motion.div>
      <div className="flex items-center justify-between mt-8 text-sm opacity-70"><Logo /><span>© {new Date().getFullYear()} CloudVault</span></div>
    </footer>
  );
}
