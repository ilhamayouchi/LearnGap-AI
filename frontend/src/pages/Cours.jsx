import { useEffect, useRef, useState } from "react";
import { ArrowLeft, ArrowRight, CircleCheck, ExternalLink, Play } from "lucide-react";
import { inscrireAuCours, lireInscription, terminerLecon } from "../api";
import Alerte from "../components/Alerte";
import ResumeProgression from "../components/ResumeProgression";
import { href } from "../format";
import useLecture from "../hooks/useLecture";

export default function Cours({ cours, profil }) {
  const [videoActive, setVideoActive] = useState(false);
  const lecture = useLecture(async (signal) => ({
    progression: profil ? await lireInscription(cours.id, signal) : null,
  }), cours.id);
  const [nouvelleProgression, setNouvelleProgression] = useState(null);
  const [envoi, setEnvoi] = useState(false);
  const [erreur, setErreur] = useState("");
  const requete = useRef(null);
  useEffect(() => () => requete.current?.abort(), []);
  const progression = nouvelleProgression || lecture.donnees?.progression;

  async function mettreAJour(action) {
    if (envoi) return;
    const controle = new AbortController();
    requete.current = controle;
    setEnvoi(true);
    setErreur("");
    try {
      const resultat = await action(controle.signal);
      if (!controle.signal.aborted) setNouvelleProgression(resultat);
    } catch (e) {
      if (!controle.signal.aborted) setErreur(e.message);
    } finally {
      if (!controle.signal.aborted) setEnvoi(false);
    }
  }

  return (
    <article key={cours.id} className="lecture">
      <a className="retour" href="#cours"><ArrowLeft size={17} /> Tous les cours</a>
      <p className="metas"><span>{cours.matiere}</span><span>{cours.chapitre}</span><span>{cours.niveau}</span></p>
      <h1>{cours.titre}</h1>
      <p className="mut intro">{cours.objectif}</p>
      {lecture.erreur && <Alerte texte={lecture.erreur} reessayer={lecture.reessayer} />}
      {erreur && <Alerte texte={erreur} />}
      <section className="inscription-cours">
        {progression ? <>
          <div className="bloc-progression">
            <b>Ton avancement</b>
            <ResumeProgression progression={progression} />
          </div>
          <a className="lien-fleche" href="#progression">Ma progression <ArrowRight size={17} /></a>
        </> : <>
          <p>Inscris-toi pour enregistrer les leçons lues et ton résultat au quiz.</p>
          {profil
            ? <button className="btn" disabled={!lecture.donnees || envoi}
                onClick={() => mettreAJour((signal) => inscrireAuCours(cours.id, signal))}>
                S’inscrire au cours <ArrowRight size={17} />
              </button>
            : <a className="btn" href={href("connexion/" + cours.id)}>Se connecter pour s’inscrire</a>}
        </>}
      </section>
      {cours.video && (
        <section className="card cours-video">
          <h2>Leçon en vidéo</h2>
          <div className="lecteur">
            {videoActive ? (
              <iframe src={"https://www.youtube-nocookie.com/embed/" + cours.video.youtubeId + "?autoplay=1"}
                title={cours.video.titre} allow="autoplay; encrypted-media; picture-in-picture" allowFullScreen />
            ) : <button onClick={() => setVideoActive(true)}>
              <Play size={21} /> Lire la vidéo
            </button>}
          </div>
          <div className="entete video-credit">
            <span>{cours.video.auteur}</span>
            <a href={"https://www.youtube.com/watch?v=" + cours.video.youtubeId} target="_blank" rel="noreferrer">
              Ouvrir sur YouTube <ExternalLink size={14} />
            </a>
          </div>
        </section>
      )}
      <section className="card cours-ecrit">
        <h2>Leçons écrites</h2>
        {cours.lecons.map((lecon, numero) => {
          const [enonce, corrige] = lecon.texte.split(/\n(?:Corrigé|Exemple de réponse) : /);
          return (
            <section key={lecon.titre} className="notion">
              <h3>{lecon.titre}</h3>
              <p>{enonce}</p>
              {corrige && <details className="corrige-lecon">
                <summary>Voir le corrigé</summary>
                <p>{corrige}</p>
              </details>}
              {progression && (progression.leconsLues.includes(numero)
                ? <span className="lecon-lue"><CircleCheck size={17} /> Leçon lue</span>
                : <button className="btn secondaire lecon-bouton" disabled={envoi}
                    aria-label={"Marquer comme lue · " + lecon.titre}
                    onClick={() => mettreAJour((signal) => terminerLecon(cours.id, numero, signal))}>
                    Marquer comme lue
                  </button>)}
            </section>
          );
        })}
      </section>
      <section className="quiz-appel">
        <div>
          <h2>Quiz de fin de cours</h2>
          <p className="mut">{cours.nombreQuestions} questions pour vérifier tes acquis.</p>
        </div>
        {progression
          ? <a className="btn" href={href("quiz/" + cours.id)}>
              {progression.quizTermine ? "Refaire le quiz" : "Commencer le quiz"} <ArrowRight size={17} />
            </a>
          : <p className="mut petit">Inscris-toi au cours pour passer le quiz.</p>}
      </section>
    </article>
  );
}
