import { useEffect, useRef, useState } from "react";
import { ArrowLeft, ArrowRight } from "lucide-react";
import { corrigerQuiz, lireInscription, lireQuiz } from "../api";
import Alerte from "../components/Alerte";
import { href } from "../format";
import useLecture from "../hooks/useLecture";

export default function Quiz({ cours, expire }) {
  const lecture = useLecture(async (signal) => {
    const progression = await lireInscription(cours.id, signal);
    return { questions: progression ? await lireQuiz(cours.id, signal) : null };
  }, cours.id);
  const [index, setIndex] = useState(0);
  const [reponses, setReponses] = useState({});
  const [envoi, setEnvoi] = useState(false);
  const [erreur, setErreur] = useState("");
  const requete = useRef(null);
  useEffect(() => () => requete.current?.abort(), []);

  async function envoyer(e) {
    e.preventDefault();
    if (envoi || reponses[question.id] === undefined) return;
    if (!derniere) {
      setIndex(index + 1);
      return;
    }
    const controle = new AbortController();
    requete.current = controle;
    setEnvoi(true);
    setErreur("");
    try {
      const diagnostic = await corrigerQuiz(cours.id, reponses, controle.signal);
      if (!controle.signal.aborted) window.location.hash = "resultats/" + diagnostic.cours;
    } catch (e) {
      if (!controle.signal.aborted) {
        if (e.statut === 401) expire();
        else setErreur(e.message);
      }
    } finally {
      if (!controle.signal.aborted) setEnvoi(false);
    }
  }

  const questions = lecture.donnees?.questions;
  const question = questions?.[index];
  const derniere = index === questions?.length - 1;
  return (
    <>
      <a className="retour" href={href("cours/" + cours.id)}><ArrowLeft size={17} /> Retour au cours</a>
      <h1>{cours.titre}</h1>
      {lecture.erreur && <Alerte texte={lecture.erreur} reessayer={lecture.reessayer} />}
      {erreur && <Alerte texte={erreur} />}
      {!lecture.donnees && !lecture.erreur && <p role="status">Chargement du quiz…</p>}
      {lecture.donnees && !questions && <p className="card section">Inscris-toi au cours pour passer le quiz.</p>}
      {question && (
        <form className="card section quiz" onSubmit={envoyer}>
          <label htmlFor="avancement">Question {index + 1} sur {questions.length}</label>
          <progress id="avancement" value={index + 1} max={questions.length} />
          <fieldset key={question.id} disabled={envoi}>
            <legend>{question.enonce}</legend>
            {question.options.map((option, i) => (
              <label className={reponses[question.id] === i ? "option choisie" : "option"} key={option}>
                <input type="radio" name={question.id} checked={reponses[question.id] === i}
                  onChange={() => setReponses({ ...reponses, [question.id]: i })} />
                {option}
              </label>
            ))}
          </fieldset>
          <div className="actions">
            {index > 0 && <button type="button" className="btn secondaire" disabled={envoi}
              onClick={() => setIndex(index - 1)}><ArrowLeft size={17} /> Précédente</button>}
            <button className="btn" disabled={envoi || reponses[question.id] === undefined}>
              {envoi ? "Correction…" : derniere ? "Voir mon parcours" : "Question suivante"} <ArrowRight size={17} />
            </button>
          </div>
        </form>
      )}
    </>
  );
}
