import { ArrowRight } from "lucide-react";
import { lireResultats } from "../api";
import Alerte from "../components/Alerte";
import Invitation from "../components/Invitation";
import Parcours from "../components/Parcours";
import { href, taux } from "../format";
import useLecture from "../hooks/useLecture";

export default function Resultats({ id }) {
  const lecture = useLecture(lireResultats, "resultats");
  if (lecture.statut === 401) return <Invitation vers="connexion" />;
  if (lecture.erreur) return <Alerte texte={lecture.erreur} reessayer={lecture.reessayer} />;
  if (!lecture.donnees) return <p role="status">Chargement de tes résultats…</p>;
  const resultat = lecture.donnees.find((r) => r.cours === id);
  if (resultat) return <Parcours resultat={resultat} />;
  return (
    <>
      <h1>Mes résultats</h1>
      <p className="mut">Dernier résultat enregistré pour chaque cours.</p>
      {lecture.donnees.length ? <div className="grille section">
        {lecture.donnees.map((r) => (
          <article className="card" key={r.cours}>
            <span className="pastille">{taux(r.pourcentage)}</span>
            <h2>{r.titre}</h2>
            <p className="mut">{r.bonnesReponses} bonnes réponses sur {r.totalQuestions}</p>
            <a className="lien-fleche" href={href("resultats/" + r.cours)}>
              Voir le parcours <ArrowRight size={17} />
            </a>
          </article>
        ))}
      </div> : <div className="card section">
        <p>Passe un quiz pour retrouver ici ton premier résultat.</p>
        <a className="btn" href="#cours">Voir les cours <ArrowRight size={17} /></a>
      </div>}
    </>
  );
}
