import { useCallback, useEffect, useMemo, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import {
  Check, Copy, Link2, Mail, Shield, Clock3, Trash2, Users,
  Download, Eye, Pencil, Share2, RefreshCw
} from 'lucide-react';
import Modal from './Modal';
import Field from './Field';
import { API } from '../api/client';
import { useToast } from '../context/ToastContext';
import { fmtDate } from '../utils/format';

const permissionOptions = [
  { value: 'VIEW', label: 'View', description: 'See file details and preview where supported.', Icon: Eye },
  { value: 'DOWNLOAD', label: 'Download', description: 'View and download the original file.', Icon: Download },
  { value: 'EDIT', label: 'Edit', description: 'Permission level reserved for file editing workflows.', Icon: Pencil },
  { value: 'SHARE', label: 'Share', description: 'Permission level for delegated sharing workflows.', Icon: Share2 },
];

function localDateTimeMin() {
  const d = new Date();
  d.setMinutes(d.getMinutes() - d.getTimezoneOffset());
  return d.toISOString().slice(0, 16);
}

function permissionLabel(value) {
  return permissionOptions.find((p) => p.value === value)?.label || value || 'Unknown';
}

export default function ShareModal({ file, onClose }) {
  const toast = useToast();
  const [tab, setTab] = useState('link');
  const [perm, setPerm] = useState('DOWNLOAD');
  const [email, setEmail] = useState('');
  const [exp, setExp] = useState('');
  const [link, setLink] = useState('');
  const [shares, setShares] = useState([]);
  const [busy, setBusy] = useState(false);
  const [loadingShares, setLoadingShares] = useState(true);
  const [revoking, setRevoking] = useState(null);

  const activeShares = useMemo(
    () => shares.filter((s) => !s.revokedAt),
    [shares]
  );

  const load = useCallback(async () => {
    setLoadingShares(true);
    try {
      const result = await API.shares(file.id);
      setShares(Array.isArray(result) ? result : (result?.content || result?.shares || []));
    } catch (error) {
      toast(error.message || 'Could not load shares', 'err');
    } finally {
      setLoadingShares(false);
    }
  }, [file.id, toast]);

  useEffect(() => { load(); }, [load]);

  const create = async (event) => {
    event.preventDefault();
    if (exp && new Date(exp).getTime() <= Date.now()) {
      toast('Expiry must be a future date and time', 'err');
      return;
    }
    if (tab === 'email' && !email.trim()) {
      toast('Enter the recipient email address', 'err');
      return;
    }

    setBusy(true);
    setLink('');
    const body = {
      permission: perm,
      expiresAt: exp ? new Date(exp).toISOString() : null,
    };

    try {
      if (tab === 'link') {
        const result = await API.shareLink(file.id, body);
        if (!result?.token) throw new Error('The server did not return a share token.');
        // The app's /s/:token route presents the public shared-file screen.
        const shareUrl = `${window.location.origin}/s/${encodeURIComponent(result.token)}`;
        setLink(shareUrl);
        toast('Secure sharing link created');
      } else {
        await API.shareEmail(file.id, { ...body, email: email.trim() });
        toast(`Shared with ${email.trim()}`);
        setEmail('');
      }
      await load();
    } catch (error) {
      toast(error.message || 'Could not create share', 'err');
    } finally {
      setBusy(false);
    }
  };

  const copyLink = async () => {
    try {
      await navigator.clipboard.writeText(link);
      toast('Link copied to clipboard');
    } catch {
      toast('Clipboard access was blocked. Select and copy the link manually.', 'err');
    }
  };

  const revoke = async (shareId) => {
    setRevoking(shareId);
    try {
      await API.revoke(shareId);
      toast('Share revoked');
      if (link) setLink('');
      await load();
    } catch (error) {
      toast(error.message || 'Could not revoke share', 'err');
    } finally {
      setRevoking(null);
    }
  };

  return (
    <Modal title={`Share “${file.name}”`} onClose={onClose}>
      <div className="flex p-1 rounded-xl bg-black/10 dark:bg-white/5 mb-4">
        {[['link', 'Public link', Link2], ['email', 'Email invite', Mail]].map(([id, label, Icon]) => (
          <button
            key={id}
            type="button"
            onClick={() => { setTab(id); setLink(''); }}
            className={`flex-1 py-2.5 text-sm font-semibold rounded-lg flex items-center justify-center gap-2 transition ${
              tab === id ? 'bg-gradient-to-r from-indigo-500 to-fuchsia-500 text-white shadow-lg' : 'opacity-70 hover:opacity-100'
            }`}
          >
            <Icon size={16} />{label}
          </button>
        ))}
      </div>

      <div className="rounded-2xl border border-violet-400/20 bg-violet-500/5 p-3 mb-4 flex gap-3">
        <Shield className="text-violet-500 shrink-0 mt-0.5" size={19} />
        <div className="text-xs leading-relaxed opacity-75">
          Public links are bearer credentials: anyone with the link can use it until it expires or you revoke it.
          Email shares require the invited account to authenticate.
        </div>
      </div>

      <form onSubmit={create} className="space-y-4">
        {tab === 'email' && (
          <div>
            <label className="block text-sm font-semibold mb-1.5">Recipient email</label>
            <Field icon={Mail} type="email" required placeholder="friend@example.com" value={email} onChange={(e) => setEmail(e.target.value)} />
          </div>
        )}

        <div>
          <label className="block text-sm font-semibold mb-2">Permission</label>
          <div className="grid grid-cols-2 gap-2">
            {permissionOptions.map(({ value, label, description, Icon }) => (
              <button
                key={value}
                type="button"
                onClick={() => setPerm(value)}
                className={`text-left rounded-xl border p-3 transition ${
                  perm === value
                    ? 'border-violet-500 bg-violet-500/10 ring-1 ring-violet-500/30'
                    : 'border-black/10 dark:border-white/10 hover:border-violet-400/50'
                }`}
              >
                <span className="flex items-center gap-2 font-semibold text-sm"><Icon size={15} />{label}</span>
                <span className="block text-[11px] opacity-60 leading-snug mt-1">{description}</span>
                {perm === value && <span className="text-[10px] text-violet-500 font-bold mt-2 block">SELECTED</span>}
              </button>
            ))}
          </div>
        </div>

        <div>
          <label className="flex items-center gap-2 text-sm font-semibold mb-1.5"><Clock3 size={15} /> Expiration <span className="font-normal opacity-50">(optional)</span></label>
          <input
            type="datetime-local"
            className="input"
            min={localDateTimeMin()}
            value={exp}
            onChange={(e) => setExp(e.target.value)}
          />
          <p className="text-[11px] opacity-55 mt-1">Leave empty to allow access until the share is revoked.</p>
        </div>

        <button className="btn-primary w-full" disabled={busy}>
          {busy ? <RefreshCw size={16} className="animate-spin" /> : tab === 'link' ? <Link2 size={16} /> : <Mail size={16} />}
          {busy ? 'Please wait…' : tab === 'link' ? 'Generate secure link' : 'Share with email'}
        </button>
      </form>

      <AnimatePresence>
        {link && (
          <motion.div initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} exit={{ opacity: 0 }} className="mt-4 rounded-xl border border-emerald-500/30 bg-emerald-500/5 p-3">
            <p className="text-sm font-semibold flex items-center gap-2 mb-2"><Check size={16} className="text-emerald-500" /> Link created</p>
            <div className="flex gap-2">
              <input readOnly value={link} className="input text-xs" onFocus={(e) => e.target.select()} />
              <button type="button" onClick={copyLink} className="btn-primary !px-3" aria-label="Copy link"><Copy size={16} /></button>
            </div>
            <p className="text-[11px] opacity-55 mt-2">Copy this link now. The original token is not stored by the server.</p>
          </motion.div>
        )}
      </AnimatePresence>

      <div className="mt-6 pt-4 border-t border-black/10 dark:border-white/10">
        <div className="flex items-center justify-between mb-3">
          <p className="text-sm font-bold flex items-center gap-2"><Users size={16} /> Manage shares</p>
          <button type="button" onClick={load} disabled={loadingShares} className="btn-ghost !p-2" aria-label="Refresh shares"><RefreshCw size={14} className={loadingShares ? 'animate-spin' : ''} /></button>
        </div>
        {loadingShares ? (
          <p className="text-xs opacity-60 py-3">Loading shares…</p>
        ) : activeShares.length === 0 ? (
          <p className="text-xs opacity-60 py-3">No active shares for this file yet.</p>
        ) : (
          <div className="space-y-2 max-h-52 overflow-y-auto">
            {activeShares.map((share) => (
              <div key={share.id} className="flex items-center gap-2 glass rounded-xl px-3 py-2.5 text-sm">
                {share.shareType === 'LINK' ? <Link2 size={16} className="shrink-0" /> : <Mail size={16} className="shrink-0" />}
                <div className="flex-1 min-w-0">
                  <p className="font-semibold truncate">{share.recipientEmail || 'Public link'}</p>
                  <p className="text-[11px] opacity-60">
                    {permissionLabel(share.permission)}
                    {share.expiresAt ? ` · Expires ${fmtDate(share.expiresAt)}` : ' · No expiry'}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => revoke(share.id)}
                  disabled={revoking === share.id}
                  aria-label="Revoke share"
                  title="Revoke access"
                  className="text-rose-400 hover:text-rose-500 disabled:opacity-40 p-2"
                >
                  {revoking === share.id ? <RefreshCw size={15} className="animate-spin" /> : <Trash2 size={15} />}
                </button>
              </div>
            ))}
          </div>
        )}
      </div>
      <p className="text-[10px] opacity-45 mt-4">
        EDIT and SHARE are displayed when the backend supports those operations. The server must enforce every permission; hiding a control is not an authorization check.
      </p>
    </Modal>
  );
}
