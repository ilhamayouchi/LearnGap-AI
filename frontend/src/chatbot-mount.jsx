import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import Chatbot from './components/Chatbot.jsx';

const PAGES_AUTH = ['connexion', 'inscription'];
const natif = window.fetch.bind(window);
const ecouteurs = new Set();

window.fetch = async (...args) => {
  const reponse = await natif(...args);
  try {
    const url = String(args[0]?.url || args[0]);
    const methode = String(args[1]?.method || args[0]?.method || 'GET').toUpperCase();
    const sessionModifiee = url.includes('/api/session') && methode !== 'GET';
    if (sessionModifiee || (url.includes('/api/') && reponse.status === 401)) {
      ecouteurs.forEach((f) => f());
    }
  } catch {}
  return reponse;
};

async function lireEmail() {
  try {
    const r = await natif('/api/session', { headers: { Accept: 'application/json' }, cache: 'no-store' });
    if (r.status !== 200) return null;
    const profil = await r.json();
    return profil?.email || null;
  } catch {
    return null;
  }
}

function Racine() {
  const [email, setEmail] = useState(null);
  const [hash, setHash] = useState(window.location.hash);

  useEffect(() => {
    let actif = true;
    let n = 0;
    const rafraichir = async () => {
      const k = ++n;
      const e = await lireEmail();
      if (actif && k === n) setEmail(e);
    };
    const surHash = () => { setHash(window.location.hash); rafraichir(); };
    const surVisible = () => { if (!document.hidden) rafraichir(); };

    rafraichir();
    ecouteurs.add(rafraichir);
    window.addEventListener('hashchange', surHash);
    window.addEventListener('focus', rafraichir);
    document.addEventListener('visibilitychange', surVisible);
    const minuteur = setInterval(rafraichir, 60000);

    return () => {
      actif = false;
      ecouteurs.delete(rafraichir);
      window.removeEventListener('hashchange', surHash);
      window.removeEventListener('focus', rafraichir);
      document.removeEventListener('visibilitychange', surVisible);
      clearInterval(minuteur);
    };
  }, []);

  const page = hash.replace(/^#\/?/, '').split(/[/?]/)[0];
  if (!email || PAGES_AUTH.includes(page)) return null;
  return <Chatbot key={email} />;
}

const el = document.createElement('div');
document.body.appendChild(el);
createRoot(el).render(<Racine />);
