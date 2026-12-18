import { useState } from "react";
import { fermerSession, lireCours, lireSession } from "./api";
import Alerte from "./components/Alerte";
import Invitation from "./components/Invitation";
import Navigation from "./components/Navigation";
import useAdresse from "./hooks/useAdresse";
import useLecture from "./hooks/useLecture";
import Accueil from "./pages/Accueil";
import Authentification from "./pages/Authentification";
import Catalogue from "./pages/Catalogue";
import Cours from "./pages/Cours";
import MaProgression from "./pages/MaProgression";
import Quiz from "./pages/Quiz";
import Resultats from "./pages/Resultats";

export default function App() {
  const [page, id, matiere, retourConnexion] = useAdresse();
  const consultation = useLecture(async (signal) => {
    const [catalogue, session] = await Promise.all([lireCours(signal), lireSession(signal)]);
    return { catalogue, session };
  }, "initial");
  const [nouvelleSession, setNouvelleSession] = useState(undefined);
  const [erreurSession, setErreurSession] = useState("");
  const [sortieEnCours, setSortieEnCours] = useState(false);
  const profil = nouvelleSession === undefined ? consultation.donnees?.session : nouvelleSession;
  const cours = consultation.donnees?.catalogue || [];
  const selection = cours.find((c) => c.id === id);

  async function deconnexion() {
    setErreurSession("");
    setSortieEnCours(true);
    try {
      await fermerSession();
      setNouvelleSession(null);
      window.location.hash = "";
    } catch (e) {
      setErreurSession(e.message);
    } finally {
      setSortieEnCours(false);
    }
  }

  function connecter(profilConnecte) {
    setNouvelleSession(profilConnecte);
    setErreurSession("");
    window.location.hash = retourConnexion === "progression" ? "progression" : id ? "cours/" + id : "";
  }

  if (page === "connexion" || page === "inscription") {
    return <Authentification key={page + id} mode={page} retour={id}
      versProgression={retourConnexion === "progression"} succes={connecter} />;
  }

  const sectionActive = page === "quiz" ? "cours" : page;
  return (
    <div className="shell">
      <Navigation sectionActive={sectionActive} profil={profil}
        sortieEnCours={sortieEnCours} deconnexion={deconnexion} />

      <main className="main">
        {erreurSession && <Alerte texte={erreurSession} />}
        {consultation.erreur && <Alerte texte={consultation.erreur} reessayer={consultation.reessayer} />}
        {!consultation.erreur && !consultation.donnees && <p role="status">Chargement de LearnGap…</p>}
        {consultation.donnees && page === "" && <Accueil cours={cours} profil={profil} />}
        {consultation.donnees && page === "cours" && !id && (
          <Catalogue key={matiere} cours={cours} matiereInitiale={matiere} />
        )}
        {selection && page === "cours" && (
          <Cours key={id + (profil?.email || "")} cours={selection} profil={profil} />
        )}
        {selection && page === "quiz" && (profil
          ? <Quiz key={id} cours={selection} expire={() => {
            setNouvelleSession(null);
            window.location.hash = "connexion/" + id;
          }} />
          : <Invitation vers={"connexion/" + id} />)}
        {consultation.donnees && page === "resultats" && (profil
          ? <Resultats key={profil.email + (id || "")} id={id} />
          : <Invitation vers="connexion" />)}
        {consultation.donnees && page === "progression" && (profil
          ? <MaProgression key={profil.email} />
          : <Invitation vers="connexion?retour=progression" />)}
        {consultation.donnees && (
          (["cours", "quiz"].includes(page) && id && !selection) ||
          !["", "cours", "quiz", "progression", "resultats"].includes(page) || (page === "quiz" && !id)
        ) && <Alerte texte="Cette page est introuvable." />}
      </main>
    </div>
  );
}
