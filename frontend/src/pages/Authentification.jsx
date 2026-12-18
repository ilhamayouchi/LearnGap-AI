import { useEffect, useRef, useState } from "react";
import { ArrowLeft, ArrowRight, BookOpenCheck } from "lucide-react";
import { ouvrirSession } from "../api";
import Alerte from "../components/Alerte";
import Marque from "../components/Marque";
import { href } from "../format";

export default function Authentification({ mode, retour, versProgression, succes }) {
  const inscription = mode === "inscription";
  const [erreur, setErreur] = useState("");
  const [envoi, setEnvoi] = useState(false);
  const requete = useRef(null);
  useEffect(() => () => requete.current?.abort(), []);

  async function envoyer(e) {
    e.preventDefault();
    if (envoi) return;
    const champs = new FormData(e.currentTarget);
    const motDePasse = champs.get("motDePasse");
    if (inscription && motDePasse !== champs.get("confirmation")) {
      setErreur("Les deux mots de passe doivent être identiques.");
      return;
    }
    const controle = new AbortController();
    requete.current = controle;
    setErreur("");
    setEnvoi(true);
    try {
      const profil = await ouvrirSession(mode, {
        nom: champs.get("nom"),
        email: champs.get("email"),
        motDePasse,
      }, controle.signal);
      if (!controle.signal.aborted) succes(profil);
    } catch (e) {
      if (!controle.signal.aborted) setErreur(e.message);
    } finally {
      if (!controle.signal.aborted) setEnvoi(false);
    }
  }

  const autre = inscription ? "connexion" : "inscription";
  return (
    <div className="auth">
      <aside className="auth-illustration">
        <Marque />
        <div>
          <span className="auth-signe" aria-hidden="true"><BookOpenCheck size={53} strokeWidth={1.45} /></span>
          <h2>Progresse à ton rythme</h2>
          <p>Retrouve tes scores et les notions à revoir après chaque quiz.</p>
        </div>
      </aside>
      <main className="auth-main">
        <a className="retour" href="#"><ArrowLeft size={17} /> Retour à l’accueil</a>
        <h1>{inscription ? "Créer un compte" : "Connexion"}</h1>
        {erreur && <Alerte texte={erreur} />}
        <form onSubmit={envoyer}>
          {inscription && <label>Ton nom
            <input name="nom" autoComplete="name" required maxLength={80} />
          </label>}
          <label>Adresse e-mail
            <input type="email" name="email" autoComplete="email" required maxLength={150} />
          </label>
          <label>Mot de passe
            <input type="password" name="motDePasse" required maxLength={128}
              minLength={inscription ? 8 : undefined}
              autoComplete={inscription ? "new-password" : "current-password"} />
          </label>
          {inscription && <>
            <p className="petit mut">Au moins 8 caractères.</p>
            <label>Confirmer le mot de passe
              <input type="password" name="confirmation" required minLength={8} maxLength={128}
                autoComplete="new-password" />
            </label>
          </>}
          <button className="btn pleine" disabled={envoi}>
            {envoi ? "Un instant…" : inscription ? "Créer mon compte" : "Se connecter"}
            <ArrowRight size={17} />
          </button>
        </form>
        <p className="mut petit">{inscription ? "Tu as déjà un compte ?" : "Première visite ?"}{" "}
          <a href={href(autre + (retour ? "/" + retour : "") + (versProgression ? "?retour=progression" : ""))}>
            {inscription ? "Se connecter" : "Créer un compte"}
          </a>
        </p>
      </main>
    </div>
  );
}
