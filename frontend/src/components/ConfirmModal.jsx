import { useState } from 'react';
import { Trash2 } from 'lucide-react';
import Modal from './Modal';
import { useToast } from '../context/ToastContext';

export default function ConfirmModal({ item, isFolder, onConfirm, onClose }) {
  const [busy, setBusy] = useState(false);
  const toast = useToast();
  const go = async () => {
    setBusy(true);
    try { await onConfirm(); onClose(); } catch (x) { toast(x.message, 'err'); setBusy(false); }
  };
  return (
    <Modal title={`Delete ${isFolder ? 'folder' : 'file'}?`} onClose={onClose}>
      <p className="opacity-70 mb-5 break-words">
        “{item.name}” {isFolder && 'and everything inside it '}will be permanently deleted. This can’t be undone.
      </p>
      <div className="flex gap-3">
        <button onClick={onClose} className="btn-ghost flex-1 glass">Keep it</button>
        <button onClick={go} disabled={busy} className="btn flex-1 bg-rose-500 text-white hover:bg-rose-600"><Trash2 size={16} /> Delete</button>
      </div>
    </Modal>
  );
}
