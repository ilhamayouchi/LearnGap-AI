import { useEffect, useState } from "react";

export default function useLecture(charger, cle) {
  const [etat, setEtat] = useState({ donnees: null, erreur: "", statut: null });
  const [version, setVersion] = useState(0);
  useEffect(() => {
    const controle = new AbortController();
    setEtat({ donnees: null, erreur: "", statut: null });
    charger(controle.signal).then(
      (donnees) => { if (!controle.signal.aborted) setEtat({ donnees, erreur: "", statut: null }); },
      (e) => { if (!controle.signal.aborted) setEtat({ donnees: null, erreur: e.message, statut: e.statut }); },
    );
    return () => controle.abort();
  }, [cle, version]);
  return { ...etat, reessayer: () => setVersion((n) => n + 1) };
}
