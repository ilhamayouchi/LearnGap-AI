import { ArrowRight, Sigma } from "lucide-react";
import { styleCours } from "../catalogue";
import CarteCours from "../components/CarteCours";
import { href } from "../format";

export default function Accueil({ cours, profil }) {
  const disponibles = [...new Set(cours.map((c) => c.matiere))];
  return (
    <>
      <section className="hero">
        <div>
          {profil && <p className="bonjour">Bonjour {profil.nom}</p>}
          <h1>Apprends à ton rythme.</h1>
          <p>Choisis une matière, suis une leçon, puis passe le quiz pour savoir quoi retravailler.</p>
          <a className="btn" href="#cours">Explorer les cours <ArrowRight size={18} /></a>
        </div>
        <div className="hero-dessin" aria-hidden="true">
          <div className="hero-forme"><Sigma size={68} strokeWidth={1.4} /></div>
          <div className="hero-maths menthe">½</div>
          <div className="hero-maths ambre">x²</div>
        </div>
      </section>
      <section className="section" aria-labelledby="matieres">
        <h2 id="matieres">Les matières</h2>
        <div className="matieres">
          {disponibles.map((matiere) => {
            const [couleur, Icone] = styleCours({ matiere });
            return (
              <a href={href("cours?matiere=" + encodeURIComponent(matiere))}
                key={matiere} className={"matiere " + couleur}>
                <Icone size={19} /> {matiere}
              </a>
            );
          })}
        </div>
      </section>
      <div className="entete section">
        <h2>Choisis un cours</h2>
        <a className="lien-fleche" href="#cours">Tous les cours <ArrowRight size={16} /></a>
      </div>
      <div className="grille">
        {disponibles.map((m) => {
          const premier = cours.find((c) => c.matiere === m);
          return <CarteCours key={premier.id} cours={premier} />;
        })}
      </div>
    </>
  );
}
