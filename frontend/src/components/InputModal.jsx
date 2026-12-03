import { useState } from 'react';
import Modal from './Modal';
import { useToast } from '../context/ToastContext';

export default function InputModal({ title, initial = '', cta, onSubmit, onClose }) {
  const [v, setV] = useState(initial);
  const [busy, setBusy] = useState(false);
  const toast = useToast();
  const go = async (e) => {
    e.preventDefault();
    if (!v.trim()) return;
    setBusy(true);
    try { await onSubmit(v.trim()); onClose(); } catch (x) { toast(x.message, 'err'); setBusy(false); }
  };
  return (
    <Modal title={title} onClose={onClose}>
      <form onSubmit={go} className="space-y-4">
        <input autoFocus className="input" value={v} maxLength={255} onChange={(e) => setV(e.target.value)} onFocus={(e) => e.target.select()} />
        <button className="btn-primary w-full" disabled={busy}>{cta}</button>
      </form>
    </Modal>
  );
}
