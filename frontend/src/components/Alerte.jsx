export default function Alerte({ texte, reessayer }) {
  return <div className="alerte" role="alert">
    <p>{texte}</p>
    {reessayer && <button className="btn secondaire" onClick={reessayer}>Réessayer</button>}
  </div>;
}
