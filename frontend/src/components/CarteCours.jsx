import { ArrowRight, Play } from "lucide-react";
import { styleCours } from "../catalogue";
import { href } from "../format";

export default function CarteCours({ cours }) {
  const [couleur, Icone, signe] = styleCours(cours);
  return (
    <article className="card carte-cours">
      <div className={"carte-visuel " + couleur} aria-hidden="true">
        <span><Icone size={26} strokeWidth={1.75} /></span><b>{signe}</b>
      </div>
      <div className="carte-contenu">
        <div className="metas">
          <span className={"meta-matiere " + couleur}>{cours.matiere}</span><span>{cours.niveau}</span>
          {cours.video && <span><Play size={13} /> Vidéo</span>}
        </div>
        <h3>{cours.titre}</h3>
        <p className="mut">{cours.objectif}</p>
        <a className="lien-fleche" href={href("cours/" + cours.id)}>Voir le cours <ArrowRight size={17} /></a>
      </div>
    </article>
  );
}
