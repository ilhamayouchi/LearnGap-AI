import { BookOpen, ChartColumn, LayoutDashboard, ListChecks, LogOut, UserRound } from "lucide-react";
import Marque from "./Marque";
import { href } from "../format";

const nav = [
  ["", "Accueil", LayoutDashboard],
  ["cours", "Tous les cours", BookOpen],
  ["progression", "Ma progression", ListChecks],
  ["resultats", "Mes résultats", ChartColumn],
];

export default function Navigation({ sectionActive, profil, sortieEnCours, deconnexion }) {
  return (
    <aside className="side">
      <Marque />
      <nav aria-label="Navigation principale">
        {nav.map(([chemin, titre, Icone]) => (
          <a href={href(chemin)} key={titre} className={sectionActive === chemin ? "nav active" : "nav"}
            aria-current={sectionActive === chemin ? "page" : undefined}>
            <Icone size={19} /> {titre}
          </a>
        ))}
      </nav>
      <div className="compte">
        {profil ? <>
          <span className="avatar"><UserRound size={19} /></span>
          <span className="nom">{profil.nom}</span>
          <button className="icone-bouton" aria-label="Se déconnecter" title="Se déconnecter"
            disabled={sortieEnCours} onClick={deconnexion}><LogOut size={18} /></button>
        </> : <>
          <a className="btn secondaire" href="#connexion">Se connecter</a>
          <a className="inscription" href="#inscription">Créer un compte</a>
        </>}
      </div>
    </aside>
  );
}
