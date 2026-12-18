async function demander(chemin, options) {
  const reponse = await fetch("/api" + chemin, options);
  if (reponse.status === 204) return null;
  const contenu = await reponse.json().catch(() => null);
  if (!reponse.ok || contenu === null) {
    const erreur = new Error(contenu?.message || "Le service LearnGap est indisponible.");
    erreur.statut = reponse.status;
    throw erreur;
  }
  return contenu;
}

function envoyer(chemin, corps, signal) {
  return demander(chemin, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(corps),
    signal,
  });
}

export const lireCours = (signal) => demander("/cours", { signal });
export const lireSession = (signal) => demander("/session", { signal });
export const lireResultats = (signal) => demander("/resultats", { signal });
export const lireInscriptions = (signal) => demander("/inscriptions", { signal });
export const lireInscription = (id, signal) => demander("/inscriptions/" + id, { signal });
export const inscrireAuCours = (id, signal) => demander("/inscriptions/" + id, { method: "POST", signal });
export const terminerLecon = (id, numero, signal) =>
  demander("/inscriptions/" + id + "/lecons/" + numero, { method: "PUT", signal });
export const ouvrirSession = (mode, formulaire, signal) => envoyer("/session/" + mode, formulaire, signal);
export const fermerSession = () => demander("/session", { method: "DELETE" });
export const lireQuiz = (id, signal) => demander("/cours/" + id + "/quiz", { signal });
export const corrigerQuiz = (id, reponses, signal) => envoyer("/cours/" + id + "/diagnostic", { reponses }, signal);
