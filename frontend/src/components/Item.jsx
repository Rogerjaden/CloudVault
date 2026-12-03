import { motion } from 'framer-motion';
import { MoreVertical } from 'lucide-react';
import FileIcon from './FileIcon';
import Tilt from './Tilt';
import { fmtDate, fmtSize, kind } from '../utils/format';

export default function Item({ item, isFolder, view, i, onOpen, onMenu }) {
  const type = isFolder ? 'folder' : kind(item.mimeType);
  const date = fmtDate(isFolder ? item.updatedAt || item.createdAt : item.createdAt);
  const menu = (e) => { e.preventDefault(); e.stopPropagation(); onMenu({ x: e.clientX, y: e.clientY, item, isFolder }); };
  const dots = (
    <button onClick={menu} aria-label="More actions" className="btn-ghost !p-1.5 rounded-lg opacity-60 hover:opacity-100"><MoreVertical size={18} /></button>
  );
  const anim = {
    layout: true, initial: { opacity: 0, y: 24, scale: 0.92 }, animate: { opacity: 1, y: 0, scale: 1 }, exit: { opacity: 0, scale: 0.8 },
    transition: { delay: Math.min(i * 0.03, 0.4), type: 'spring', stiffness: 260, damping: 24 },
  };

  if (view === 'list')
    return (
      <motion.div {...anim} whileHover={{ x: 6 }} onClick={() => onOpen(item, isFolder)} onContextMenu={menu}
        className="glass rounded-2xl px-4 py-3 flex items-center gap-4 cursor-pointer hover:border-violet-400/50 transition-colors">
        <FileIcon type={type} size={38} />
        <p className="flex-1 truncate font-semibold">{item.name}</p>
        <span className="hidden sm:block w-24 text-sm opacity-60">{isFolder ? '' : fmtSize(item.sizeBytes)}</span>
        <span className="hidden md:block w-28 text-sm opacity-60">{date}</span>
        {dots}
      </motion.div>
    );

  return (
    <motion.div {...anim}>
      <Tilt onClick={() => onOpen(item, isFolder)} onContextMenu={menu}
        className="glass rounded-3xl p-4 cursor-pointer relative hover:border-violet-400/50 hover:shadow-violet-500/25 transition-shadow">
        <div className="flex justify-between items-start mb-4"><FileIcon type={type} size={52} />{dots}</div>
        <p className="font-semibold truncate">{item.name}</p>
        <p className="text-xs opacity-60 mt-1">{isFolder ? date : fmtSize(item.sizeBytes)}</p>
        {!isFolder && <p className="text-xs opacity-60">{date}</p>}
      </Tilt>
    </motion.div>
  );
}
