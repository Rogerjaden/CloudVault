import { motion } from 'framer-motion';
import { FolderOpen, Share2, UploadCloud } from 'lucide-react';

const steps = [[UploadCloud, 'Upload', 'Drag in photos, documents, or whole project files.'], [FolderOpen, 'Organize', 'Sort them into folders and rename anything.'], [Share2, 'Share', 'Send a link or invite someone by email.']];

export default function Steps() {
  return (
    <section className="max-w-4xl mx-auto px-5 py-24">
      <h2 className="text-4xl font-extrabold text-center mb-14">Three steps from clutter to shared</h2>
      <div className="relative grid md:grid-cols-3 gap-8">
        <motion.div initial={{ scaleX: 0 }} whileInView={{ scaleX: 1 }} viewport={{ once: true }} transition={{ duration: 1.2 }}
          className="hidden md:block absolute top-8 left-[16%] right-[16%] h-0.5 origin-left bg-gradient-to-r from-indigo-500 via-violet-500 to-fuchsia-500" />
        {steps.map(([Icon, t, d], i) => (
          <motion.div key={t} initial={{ opacity: 0, scale: 0.7 }} whileInView={{ opacity: 1, scale: 1 }} viewport={{ once: true }} transition={{ delay: i * 0.25, type: 'spring' }} className="relative text-center">
            <div className="mx-auto grid place-items-center w-16 h-16 rounded-full glass text-violet-400 mb-4"><Icon size={26} /></div>
            <h3 className="text-xl font-bold">{t}</h3>
            <p className="opacity-65 mt-1">{d}</p>
          </motion.div>
        ))}
      </div>
    </section>
  );
}
