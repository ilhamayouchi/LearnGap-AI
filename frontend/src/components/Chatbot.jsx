import React, { useState, useEffect, useRef } from 'react';
import './Chatbot.css';

const API = (import.meta.env.VITE_API_URL || 'http://localhost:8010') + '/api/chat';
const SUGGESTIONS = ['Mes lacunes', 'Recommande-moi des cours', 'Génère un quiz', 'Explique-moi une notion'];
const WELCOME = {
  role: 'assistant',
  content: 'Bonjour ! Je suis ton assistant **LearnGap**. Je peux t’expliquer une notion, repérer tes lacunes et te recommander des cours.'
};

const svg = (d, extra = {}) => (
  <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" strokeWidth="2"
       strokeLinecap="round" strokeLinejoin="round" aria-hidden="true" {...extra}>{d}</svg>
);
const IconChat = () => svg(<path d="M21 12a8 8 0 0 1-11.6 7.1L4 20l1-4.6A8 8 0 1 1 21 12Z" />);
const IconClose = () => svg(<path d="M6 6l12 12M18 6 6 18" />);
const IconSend = () => svg(<path d="M22 2 11 13M22 2l-7 20-4-9-9-4 20-7Z" />, { width: 20, height: 20 });
const IconReset = () => svg(<path d="M3 12a9 9 0 1 0 3-6.7M3 4v5h5" />, { width: 18, height: 18 });
const Avatar = () => <span className="lgc-avatar" aria-hidden="true">{svg(<path d="M12 3l2.4 5.6L20 11l-5.6 2.4L12 19l-2.4-5.6L4 11l5.6-2.4L12 3Z" />, { width: 16, height: 16 })}</span>;

// Mise en forme sûre : **gras** et `code`, sans HTML injecté
function Rich({ text }) {
  return text.split('\n').map((line, i) => {
    if (!line.trim()) return <div key={i} className="lgc-gap" />;
    return (
      <p key={i}>
        {line.split(/(\*\*[^*]+\*\*|`[^`]+`)/g).map((part, j) => {
          if (part.length > 4 && part.startsWith('**') && part.endsWith('**')) return <strong key={j}>{part.slice(2, -2)}</strong>;
          if (part.length > 2 && part.startsWith('`') && part.endsWith('`')) return <code key={j}>{part.slice(1, -1)}</code>;
          return part;
        })}
      </p>
    );
  });
}

export default function Chatbot() {
  const [open, setOpen] = useState(false);
  const [tip, setTip] = useState(false);
  const [text, setText] = useState('');
  const [busy, setBusy] = useState(false);
  const [messages, setMessages] = useState([WELCOME]);
  const endRef = useRef(null);
  const inputRef = useRef(null);

  useEffect(() => { endRef.current?.scrollIntoView({ behavior: 'smooth', block: 'end' }); }, [messages, busy, open]);
  useEffect(() => { if (open) inputRef.current?.focus(); }, [open]);

  useEffect(() => {
    let seen = false;
    try { seen = sessionStorage.getItem('lgc-tip') === '1'; } catch {}
    if (seen) return;
    const a = setTimeout(() => setTip(true), 1500);
    const b = setTimeout(() => setTip(false), 9500);
    return () => { clearTimeout(a); clearTimeout(b); };
  }, []);

  useEffect(() => {
    const onKey = e => { if (e.key === 'Escape') setOpen(false); };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, []);

  function toggle() {
    setOpen(o => !o);
    setTip(false);
    try { sessionStorage.setItem('lgc-tip', '1'); } catch {}
  }

  async function send(q, base = messages) {
    q = q.trim();
    if (!q || busy) return;
    const history = base.filter(m => m !== WELCOME && !m.error).slice(-10).map(({ role, content }) => ({ role, content }));
    setMessages([...base, { role: 'user', content: q }]);
    setText('');
    setBusy(true);
    try {
      const r = await fetch(API, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message: q, history })
      });
      if (!r.ok) throw new Error();
      const d = await r.json();
      setMessages(p => [...p, { role: 'assistant', content: d.reply, sources: d.sources }]);
    } catch {
      setMessages(p => [...p, { role: 'assistant', error: true, retry: q, content: 'Je n’arrive pas à répondre pour le moment. Vérifie que le service du chatbot et Ollama sont lancés.' }]);
    } finally {
      setBusy(false);
    }
  }

  function retry(m, i) {
    send(m.retry, messages.slice(0, i - 1));
  }

  const onlyWelcome = messages.length === 1;

  return (
    <div className="lgc-root">
      {tip && !open && (
        <div className="lgc-tip" role="status">
          <button className="lgc-tip-x" onClick={() => setTip(false)} aria-label="Fermer l’info-bulle">×</button>
          <strong>Besoin d’aide ?</strong>
          <span>Pose-moi une question sur tes cours.</span>
        </div>
      )}

      {open && (
        <section className="lgc-panel" role="dialog" aria-label="Assistant LearnGap">
          <header className="lgc-head">
            <Avatar />
            <div className="lgc-title">
              <strong>Assistant LearnGap</strong>
              <span><i className="lgc-dot" />En ligne</span>
            </div>
            <button className="lgc-icon" onClick={() => setMessages([WELCOME])} aria-label="Nouvelle conversation" title="Nouvelle conversation"><IconReset /></button>
            <button className="lgc-icon" onClick={() => setOpen(false)} aria-label="Fermer" title="Fermer"><IconClose /></button>
          </header>

          <div className="lgc-body" aria-live="polite">
            {messages.map((m, i) => (
              <div key={i} className={'lgc-row ' + m.role}>
                {m.role === 'assistant' && <Avatar />}
                <div className={'lgc-bubble' + (m.error ? ' is-error' : '')}>
                  <Rich text={m.content} />
                  {m.error && <button className="lgc-retry" onClick={() => retry(m, i)} disabled={busy}>Réessayer</button>}
                  {m.sources?.length > 0 && (
                    <div className="lgc-sources">
                      {m.sources.map(s => <span key={s}>{s.replace(/\.(json|md|txt)$/i, '')}</span>)}
                    </div>
                  )}
                </div>
              </div>
            ))}
            {busy && (
              <div className="lgc-row assistant">
                <Avatar />
                <div className="lgc-bubble lgc-typing" aria-label="Réponse en cours"><i /><i /><i /></div>
              </div>
            )}
            {onlyWelcome && !busy && (
              <div className="lgc-chips">
                {SUGGESTIONS.map(s => <button key={s} onClick={() => send(s)}>{s}</button>)}
              </div>
            )}
            <div ref={endRef} />
          </div>

          <form className="lgc-form" onSubmit={e => { e.preventDefault(); send(text); }}>
            <input
              ref={inputRef}
              aria-label="Ta question"
              value={text}
              maxLength={4000}
              onChange={e => setText(e.target.value)}
              placeholder="Écris ta question…"
            />
            <button className="lgc-send" disabled={busy || !text.trim()} aria-label="Envoyer"><IconSend /></button>
          </form>
        </section>
      )}

      <button className={'lgc-fab' + (open ? ' is-open' : '')} onClick={toggle} aria-expanded={open} aria-label={open ? 'Fermer l’assistant' : 'Ouvrir l’assistant LearnGap'}>
        {open ? <IconClose /> : <><IconChat /><span>Assistant IA</span></>}
      </button>
    </div>
  );
}