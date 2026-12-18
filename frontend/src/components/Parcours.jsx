import { useState } from "react";
import { ArrowLeft, ArrowRight, BookOpen, Compass, ExternalLink } from "lucide-react";
import { href, taux } from "../format";

export default function Parcours({ resultat }) {
  const [choix, setChoix] = useState("");
  const lacune = resultat.remediations.find((r) => r.maitrise.competence === choix) || resultat.remediations[0];
  const titre = lacune ? "Mon parcours de remédiation" : "Mon parcours de consolidation";
  return (
    <>
      <a className="retour" href="#resultats"><ArrowLeft size={17} /> Mes résultats</a>
      <header className="bilan">
        <div>
          <h1>{resultat.titre}</h1>
          <p>{resultat.bonnesReponses} bonnes réponses sur {resultat.totalQuestions}</p>
        </div>
        <div className="score">{taux(resultat.pourcentage)}</div>
      </header>
      <section className="section" aria-labelledby="titre-parcours">
        <h2 id="titre-parcours"><Compass className="icon-parcours" size={23} /> {titre}</h2>
        <p className="mut">{lacune
          ? "Suis les étapes dans l’ordre. Les ressources sont choisies selon les notions à retravailler."
          : "Tu as acquis les notions évaluées. Suis ces étapes pour les consolider."}</p>
        <p className="mut petit">{resultat.recommandationsDisponibles
          ? "Ressources classées par DistilBERT."
          : "Le service de recommandation est indisponible pour le moment."}</p>
        <ol className="route-remediation">
          {resultat.parcoursPropose.map((etape, index) => (
            <li className="route-etape" key={etape.competence}>
              <span className="numero-etape" aria-hidden="true">{index + 1}</span>
              <article className="card">
                <p className="mut petit motif-etape">{etape.motif}</p>
                <h3>{etape.titre}</h3>
                <p>{etape.rappel}</p>
                {etape.liens.map((lien) => (
                  <a className="ressource-parcours" key={lien.lien} href={lien.lien}
                    target="_blank" rel="noreferrer">
                    <BookOpen size={20} />
                    <span>
                      <b>{lien.titre}</b>
                      <span className="source-parcours">{lien.fournisseur} · {lien.langue}</span>
                      <span className="description-parcours">{lien.description}</span>
                    </span>
                    <ExternalLink size={16} aria-label="S’ouvre dans un nouvel onglet" />
                  </a>
                ))}
                {!etape.liens.length && <p className="mut petit">Utilise ce rappel pour travailler la notion.</p>}
              </article>
            </li>
          ))}
        </ol>
      </section>
      <section className="card section">
        <h2>Mes acquis par notion</h2>
        <ul className="maitrise">
          {resultat.maitrises.map((m) => <li key={m.competence}>
            <span>{m.titre}</span>
            <progress aria-label={m.titre} value={m.pourcentage} max="100" />
            <b>{taux(m.pourcentage)}</b>
          </li>)}
        </ul>
      </section>
      {lacune && <section className="section">
        <h2>Correction de mes erreurs</h2>
          <label className="selecteur">Notion à revoir
            <select value={lacune.maitrise.competence} onChange={(e) => setChoix(e.target.value)}>
              {resultat.remediations.map((r) => <option key={r.maitrise.competence} value={r.maitrise.competence}>
                {r.maitrise.titre} · {taux(r.maitrise.pourcentage)}
              </option>)}
            </select>
          </label>
          <section className="card">
            <ul>{lacune.corrections.map((point, i) => <li key={i}>{point}</li>)}</ul>
            {!!lacune.prerequis.length && <>
              <h3>Prérequis</h3>
              <ul>{lacune.prerequis.map((p) => (
                <li key={p.competence}>{p.titre} <span className="pastille">
                  {p.statut}{p.pourcentage !== null && " · " + taux(p.pourcentage)}
                </span></li>
              ))}</ul>
            </>}
          </section>
      </section>}
      <div className="actions section">
        <a className="btn secondaire" href={href("cours/" + resultat.cours)}>Relire le cours</a>
        <a className="btn" href={href("quiz/" + resultat.cours)}>Refaire le quiz <ArrowRight size={17} /></a>
      </div>
    </>
  );
}
