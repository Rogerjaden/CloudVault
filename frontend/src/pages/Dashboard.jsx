import { useCallback, useEffect, useRef, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { API } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import useUploads from '../hooks/useUploads';
import { saveBlob } from '../utils/format';
import Sidebar from '../components/Sidebar';
import Toolbar from '../components/Toolbar';
import Breadcrumbs from '../components/Breadcrumbs';
import Item from '../components/Item';
import ContextMenu from '../components/ContextMenu';
import UploadZone from '../components/UploadZone';
import EmptyState from '../components/EmptyState';
import Confetti from '../components/Confetti';
import InputModal from '../components/InputModal';
import ConfirmModal from '../components/ConfirmModal';
import ShareModal from '../components/ShareModal';
import PreviewModal from '../components/PreviewModal';
import SharedWithMe from './SharedWithMe';

export default function Dashboard() {
  const toast = useToast();
  const { refresh } = useAuth();
  const [path, setPath] = useState([{ id: null, name: 'My Vault' }]);
  const [folders, setFolders] = useState([]);
  const [files, setFiles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [view, setViewState] = useState(localStorage.getItem('view') || 'grid');
  const [q, setQ] = useState('');
  const [menu, setMenu] = useState(null);
  const [modal, setModal] = useState(null);
  const [side, setSide] = useState(false);
  const [activeSection, setActiveSection] = useState('vault');
  const [boom, setBoom] = useState(false);
  const fileInput = useRef();
  const searchRef = useRef();
  const cur = path[path.length - 1].id;
  const setView = (v) => { setViewState(v); localStorage.setItem('view', v); };

  const load = useCallback(async () => {
    setLoading(true);
    try {
      if (q.trim()) {
        const [f, fo] = await Promise.all([API.searchFiles(q.trim()), API.searchFolders(q.trim())]);
        setFiles(f.content); setFolders(fo.content);
      } else if (cur) {
        const c = await API.contents(cur);
        setFolders(c.folders); setFiles(c.files);
      } else {
        // Backend has no "list root files" endpoint, so search "." and keep files with no folder
        const [fo, f] = await Promise.all([API.roots(), API.searchFiles('.')]);
        setFolders(fo); setFiles(f.content.filter((x) => !x.folderId));
      }
    } catch (e) { toast(e.message, 'err'); }
    setLoading(false);
  }, [cur, q, toast]);

  useEffect(() => { const t = setTimeout(load, q ? 300 : 0); return () => clearTimeout(t); }, [load, q]);

  const sync = () => { load(); refresh(); };
  const { uploads, start } = useUploads(cur, () => { sync(); setBoom(true); setTimeout(() => setBoom(false), 2600); });

  const openFolder = (f) => { setQ(''); setPath((p) => [...p, { id: f.id, name: f.name }]); };
  const run = (a, { item, isFolder }) => {
    if (a === 'open') return isFolder ? openFolder(item) : setModal({ type: 'preview', item });
    if (a === 'download') return API.download(item.id).then((b) => saveBlob(b, item.name)).catch((e) => toast(e.message, 'err'));
    setModal({ type: a, item, isFolder });
  };

  useEffect(() => {
    const k = (e) => {
      if (modal || /INPUT|TEXTAREA|SELECT/.test(e.target.tagName)) return;
      if (e.key === '/') { e.preventDefault(); searchRef.current?.focus(); }
      if (e.key === 'n') setModal({ type: 'new' });
      if (e.key === 'u') fileInput.current?.click();
      if (e.key === 'g') setView(view === 'grid' ? 'list' : 'grid');
    };
    window.addEventListener('keydown', k);
    return () => window.removeEventListener('keydown', k);
  }, [modal, view]);

  const close = () => setModal(null);
  const del = modal?.isFolder ? API.delFolder : API.delFile;
  const modalEl = () => {
    if (!modal) return null;
    const { type, item, isFolder } = modal;
    if (type === 'new') return <InputModal key="new" title="New folder" cta="Create folder" onClose={close} onSubmit={(name) => API.createFolder({ name, parentFolderId: cur }).then(() => { toast('Folder created'); sync(); })} />;
    if (type === 'rename') return <InputModal key="ren" title="Rename" initial={item.name} cta="Save name" onClose={close} onSubmit={(name) => (isFolder ? API.renameFolder : API.renameFile)(item.id, name).then(() => { toast('Renamed'); sync(); })} />;
    if (type === 'delete') return <ConfirmModal key="del" item={item} isFolder={isFolder} onClose={close} onConfirm={() => del(item.id).then(() => { toast('Deleted'); sync(); })} />;
    if (type === 'share') return <ShareModal key="share" file={item} onClose={close} />;
    if (type === 'preview') return <PreviewModal key="prev" file={item} onClose={close} />;
  };

  const items = [...folders.map((x) => [x, true]), ...files.map((x) => [x, false])];
  const wrap = view === 'grid' ? 'grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 2xl:grid-cols-6 gap-4' : 'flex flex-col gap-2';

  return (
    <div className="flex h-screen overflow-hidden">
      <Sidebar open={side} onClose={() => setSide(false)} onNew={() => { setActiveSection('vault'); setModal({ type: 'new' }); }} onUpload={() => { setActiveSection('vault'); fileInput.current.click(); }}
        activeSection={activeSection}
        onHome={() => { setActiveSection('vault'); setQ(''); setPath((p) => p.slice(0, 1)); }}
        onShared={() => { setActiveSection('shared'); setQ(''); }} />
      <main className="flex-1 min-w-0 flex flex-col">
        <Toolbar q={q} setQ={setQ} view={view} setView={setView} onMenu={() => setSide(true)} searchRef={searchRef} />
        <div className="flex-1 overflow-y-auto px-4 pb-10 md:px-8" onContextMenu={(e) => e.preventDefault()}>
          {activeSection === 'shared' ? <SharedWithMe /> : <>
          {q ? <h2 className="text-lg font-bold mb-6">Results for “{q}”</h2> : <Breadcrumbs path={path} onGo={(i) => setPath((p) => p.slice(0, i + 1))} />}
          {loading && !items.length ? (
            <div className={wrap}>{Array.from({ length: 8 }).map((_, i) => <div key={i} className={`glass animate-pulse ${view === 'grid' ? 'h-36 rounded-3xl' : 'h-16 rounded-2xl'}`} />)}</div>
          ) : items.length ? (
            <motion.div layout className={wrap}>
              <AnimatePresence mode="popLayout">
                {items.map(([item, isFolder], i) => <Item key={item.id} item={item} isFolder={isFolder} view={view} i={i} onOpen={(it, f) => run('open', { item: it, isFolder: f })} onMenu={setMenu} />)}
              </AnimatePresence>
            </motion.div>
          ) : <EmptyState searching={!!q} />}
          </>}
        </div>
      </main>
      <input ref={fileInput} type="file" multiple hidden onChange={(e) => { start(e.target.files); e.target.value = ''; }} />
      <UploadZone uploads={uploads} onFiles={start} />
      <ContextMenu menu={menu} onClose={() => setMenu(null)} onAction={run} />
      <AnimatePresence>{modalEl()}</AnimatePresence>
      <Confetti show={boom} />
    </div>
  );
}
