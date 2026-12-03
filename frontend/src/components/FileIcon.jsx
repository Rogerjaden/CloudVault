import { Archive, File as Doc, FileCode, FileText, Film, Folder, Image as Img, Music } from 'lucide-react';

const map = {
  folder: [Folder, 'from-amber-400 to-orange-500'], image: [Img, 'from-pink-400 to-rose-500'],
  video: [Film, 'from-purple-400 to-indigo-500'], audio: [Music, 'from-emerald-400 to-teal-500'],
  pdf: [FileText, 'from-red-400 to-rose-600'], archive: [Archive, 'from-yellow-400 to-amber-600'],
  text: [FileCode, 'from-sky-400 to-blue-500'], file: [Doc, 'from-slate-400 to-slate-600'],
};

export default function FileIcon({ type, size = 44 }) {
  const [Icon, color] = map[type] || map.file;
  return (
    <div className={`grid place-items-center rounded-2xl bg-gradient-to-br ${color} text-white shadow-lg shrink-0`} style={{ width: size, height: size }}>
      <Icon size={size * 0.5} />
    </div>
  );
}
