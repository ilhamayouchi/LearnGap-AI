import argparse
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
from pathlib import Path
from assistant_chat import repondre as repondre_chat


CHAMPS_LIEN = ("titre", "description", "fournisseur", "langue", "lien")


def recommander(index, matiere, competences):
    candidates = [r for r in index["ressources"] if r["matiere"] == matiere]
    resultat = {}
    for competence in competences:
        notion = index["notions"].get(competence)
        if notion is None:
            resultat[competence] = []
            continue

        # Les vecteurs ont une norme de 1. Leur produit scalaire donne le cosinus.
        def cosine(ressource):
            return sum(a * b for a, b in zip(notion["vecteur"], ressource["vecteur"], strict=True))

        ressources_du_chapitre = [r for r in candidates if notion["chapitre"] in r["chapitres"]]
        classement = sorted(ressources_du_chapitre, key=cosine, reverse=True)
        resultat[competence] = [
            {champ: ressource[champ] for champ in CHAMPS_LIEN}
            for ressource in classement[:3]
        ]
    return resultat


class Api(BaseHTTPRequestHandler):
    def repondre(self, statut, donnees):
        contenu = json.dumps(donnees, ensure_ascii=False).encode("utf-8")
        self.send_response(statut)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(contenu)))
        self.end_headers()
        self.wfile.write(contenu)

    def do_GET(self):
        if self.path == "/sante":
            self.repondre(200, {"modele": self.server.index["modele"]})
        else:
            self.repondre(404, {"erreur": "Adresse inconnue"})

    def do_POST(self):
        if self.path == "/chat":
            self.chat()
            return
        if self.path != "/recommandations":
            self.repondre(404, {"erreur": "Adresse inconnue"})
            return
        try:
            taille = int(self.headers.get("Content-Length", "0"))
            if not 0 < taille <= 16384:
                raise ValueError
            requete = json.loads(self.rfile.read(taille))
            if not isinstance(requete, dict):
                raise ValueError
            matiere = requete.get("matiere")
            competences = requete.get("competences")
            if not (isinstance(matiere, str) and isinstance(competences, list)
                    and all(isinstance(cle, str) for cle in competences)):
                raise ValueError
        except ValueError:
            self.repondre(400, {"erreur": "Indique une matière et une liste de compétences."})
            return
        self.repondre(200, recommander(self.server.index, matiere, competences))

    def chat(self):
        try:
            taille = int(self.headers.get("Content-Length", "0"))
            if not 0 < taille <= 65536:
                raise ValueError
            donnees = json.loads(self.rfile.read(taille))
            message = donnees["message"].strip()
            historique = donnees.get("history") or []
            if not 0 < len(message) <= 2000 or not isinstance(historique, list) or len(historique) > 4:
                raise ValueError
            for entree in historique:
                if entree["role"] not in ("user", "assistant") or not isinstance(entree["content"], str):
                    raise ValueError
                if len(entree["content"]) > 1500:
                    raise ValueError
        except (ValueError, AttributeError, KeyError, TypeError):
            self.repondre(400, {"message": "Question ou historique invalide."})
            return
        self.repondre(200, repondre_chat(message, historique))


if __name__ == "__main__":
    options = argparse.ArgumentParser()
    options.add_argument("--port", type=int, default=8091)
    port = options.parse_args().port
    fichier = Path(__file__).with_name("vecteurs.json")
    index = json.loads(fichier.read_text(encoding="utf-8"))
    with ThreadingHTTPServer(("127.0.0.1", port), Api) as serveur:
        serveur.index = index
        print(f"Recommandations DistilBERT sur http://127.0.0.1:{port}", flush=True)
        serveur.serve_forever()
