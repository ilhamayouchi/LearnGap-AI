import { taux } from "../format";

export default function ResumeProgression({ progression }) {
  const lues = progression.leconsLues.length;
  return (
    <div className="resume-progression">
      <div className="entete-progression">
        <span>{lues}/{progression.totalLecons} leçons lues · {progression.quizTermine ? "Quiz passé" : "Quiz à passer"}</span>
        <b>{taux(progression.pourcentage)}</b>
      </div>
      <progress aria-label={"Progression de " + progression.titre}
        value={progression.pourcentage} max="100" />
    </div>
  );
}
