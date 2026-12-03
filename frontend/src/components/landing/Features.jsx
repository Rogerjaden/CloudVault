import { motion } from 'framer-motion';
import { FolderTree, Link2, Mail, Search, ShieldCheck, Zap } from 'lucide-react';
import Tilt from '../Tilt';

const items = [
  [Zap, 'Drag-and-drop uploads', 'Drop files anywhere on the page and watch live progress. Files up to 100 MB.'],
  [FolderTree, 'Nested folders', 'Organize files the way you think, with folders inside folders.'],
  [Link2, 'Share by link', 'Create a public link with view or download access, and set an expiry date.'],
  [Mail, 'Share by email', 'Give a specific person access, and revoke it any time.'],
  [ShieldCheck, 'Private by default', 'Only you can see your files until you decide to share them.'],
  [Search, 'Instant search', 'Find any file or folder by name as you type.'],
];

export default function Features() {
  return (
    <section className="max-w-6xl mx-auto px-5 py-24">
      <h2 className="text-4xl md:text-5xl font-extrabold max-w-xl">Everything your files need, nothing they don’t.</h2>
      <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-5 mt-12">
        {items.map(([Icon, title, text], i) => (
          <motion.div key={title} initial={{ opacity: 0, y: 40 }} whileInView={{ opacity: 1, y: 0 }} viewport={{ once: true, margin: '-60px' }} transition={{ delay: (i % 3) * 0.1 }}>
            <Tilt max={10} className="glass rounded-3xl p-6 h-full hover:border-violet-400/50 transition-colors">
              <div className="grid place-items-center w-12 h-12 rounded-2xl bg-gradient-to-br from-indigo-500 to-fuchsia-500 text-white mb-4 shadow-lg shadow-violet-500/30"><Icon size={22} /></div>
              <h3 className="text-xl font-bold">{title}</h3>
              <p className="opacity-65 mt-2">{text}</p>
            </Tilt>
          </motion.div>
        ))}
      </div>
    </section>
  );
}
