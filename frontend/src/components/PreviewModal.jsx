import { useEffect, useState } from 'react';
import { Download } from 'lucide-react';
import Modal from './Modal';
import FileIcon from './FileIcon';
import Loader from './Loader';
import { API } from '../api/client';
import { fmtSize, kind, saveBlob } from '../utils/format';

export default function PreviewModal({ file, onClose }) {
  const [url, setUrl] = useState(null);
  const k = kind(file.mimeType);
  const canPreview = ['image', 'pdf', 'video', 'audio', 'text'].includes(k);

  useEffect(() => {
    if (!canPreview) return;
    let u;
    (file.shared ? API.previewEmailShare(file.id) : API.download(file.id)).then((b) => setUrl((u = URL.createObjectURL(b)))).catch(() => {});
    return () => u && URL.revokeObjectURL(u);
  }, [file.id, canPreview, file.shared]);

  const download = () => (file.shared ? API.downloadEmailShare(file.id) : API.download(file.id))
    .then((b) => saveBlob(b, file.name));
  return (
    <Modal title={file.name} onClose={onClose} wide>
      <div className="rounded-2xl bg-black/10 dark:bg-black/30 grid place-items-center min-h-[40vh] overflow-hidden">
        {!canPreview ? (
          <div className="text-center py-10"><div className="inline-block mb-3"><FileIcon type={k} size={72} /></div><p className="opacity-60">No preview for this file type</p></div>
        ) : !url ? <Loader />
        : k === 'image' ? <img src={url} alt={file.name} className="max-h-[60vh] object-contain" />
        : k === 'video' ? <video src={url} controls className="max-h-[60vh] w-full" />
        : k === 'audio' ? <audio src={url} controls className="w-full m-6" />
        : <iframe src={url} title={file.name} className="w-full h-[60vh] bg-white" />}
      </div>
      <div className="flex items-center justify-between mt-4">
        <span className="text-sm opacity-60">{fmtSize(file.sizeBytes)}</span>
        {(!file.shared || file.canDownload) && (
          <button onClick={download} className="btn-primary"><Download size={16} /> Download</button>
        )}
      </div>
    </Modal>
  );
}
