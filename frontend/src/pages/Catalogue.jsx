import { useState } from "react";
import { Search } from "lucide-react";
import CarteCours from "../components/CarteCours";

const normaliser = (texte) => texte.toLowerCase().normalize("NFD").replace(/\p{M}/gu, "");

export default function Catalogue({ cours, matiereInitiale }) {
  const disponibles = [...new Set(cours.map((c) => c.matiere))];
  const [matiere, setMatiere] = useState(disponibles.includes(matiereInitiale) ? matiereInitiale : "");
  const [chapitre, setChapitre] = useState("");
  const [recherche, setRecherche] = useState("");
  const coursMatiere = matiere ? cours.filter((c) => c.matiere === matiere) : cours;
  const chapitres = [...new Set(coursMatiere.map((c) => c.chapitre))];
  const requete = normaliser(recherche.trim());
  const liste = coursMatiere.filter((c) =>
    (!chapitre || c.chapitre === chapitre) &&
    [c.titre, c.objectif, c.chapitre, c.matiere].some((t) => normaliser(t).includes(requete)));
  return (
    <>
      <h1>Tous les cours</h1>
      <p className="mut">{liste.length} cours {matiere ? "· " + matiere : "· Toutes les matières"}</p>
      <div className="filtres">
        <label className="recherche"><Search size={17} />
          <input type="search" aria-label="Rechercher un cours" placeholder="Rechercher un cours"
            value={recherche} onChange={(e) => setRecherche(e.target.value)} />
        </label>
        <select aria-label="Matière" value={matiere} onChange={(e) => {
          setMatiere(e.target.value);
          setChapitre("");
        }}>
          <option value="">Toutes les matières</option>
          {disponibles.map((m) => <option key={m}>{m}</option>)}
        </select>
        <select aria-label="Chapitre" value={chapitre} onChange={(e) => setChapitre(e.target.value)}>
          <option value="">Tous les chapitres</option>
          {chapitres.map((c) => <option key={c}>{c}</option>)}
        </select>
      </div>
      {liste.length ? <div className="grille">{liste.map((c) => <CarteCours key={c.id} cours={c} />)}</div>
        : <p className="card">Aucun cours ne correspond à la recherche.</p>}
    </>
  );
}
