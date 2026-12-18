import { ArrowRight } from "lucide-react";
import { lireInscriptions } from "../api";
import Alerte from "../components/Alerte";
import Invitation from "../components/Invitation";
import ResumeProgression from "../components/ResumeProgression";
import { href, taux } from "../format";
import useLecture from "../hooks/useLecture";

export default function MaProgression() {
  const lecture = useLecture(lireInscriptions, "inscriptions");
  if (lecture.statut === 401) return <Invitation vers="connexion?retour=progression" />;
  if (lecture.erreur) return <Alerte texte={lecture.erreur} reessayer={lecture.reessayer} />;
  if (!lecture.donnees) return <p role="status">Chargement de ta progression…</p>;

  return (
    <>
      <h1>Ma progression</h1>
      <p className="mut">Retrouve les cours auxquels tu es inscrit et ce qu’il te reste à faire.</p>
      {lecture.donnees.length ? (
        <div className="grille section">
          {lecture.donnees.map((cours) => (
            <article className="card carte-progression" key={cours.cours}>
              <span className="pastille">{cours.matiere}</span>
              <h2>{cours.titre}</h2>
              <ResumeProgression progression={cours} />
              {cours.quizTermine && <p className="petit mut">Dernier score au quiz · {taux(cours.scoreQuiz)}</p>}
              <a className="lien-fleche" href={href("cours/" + cours.cours)}>
                {cours.pourcentage === 100 ? "Revoir le cours" : "Continuer le cours"} <ArrowRight size={17} />
              </a>
            </article>
          ))}
        </div>
      ) : <div className="card section">
        <p>Tu peux t’inscrire à un cours depuis le catalogue.</p>
        <a className="btn" href="#cours">Voir les cours <ArrowRight size={17} /></a>
      </div>}
    </>
  );
}
