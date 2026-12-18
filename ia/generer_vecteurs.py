import argparse
import json
from pathlib import Path


DOSSIER = Path(__file__).resolve().parent
CATALOGUE = DOSSIER.parent / "backend/src/main/resources/data/ressources-remediation.json"
MODELE = "distilbert-base-uncased"


def charger_textes():
    textes = json.loads((DOSSIER / "textes.json").read_text(encoding="utf-8"))
    ressources = json.loads(CATALOGUE.read_text(encoding="utf-8"))
    phrases = [notion["texte"] for notion in textes["notions"].values()]
    for ressource in ressources:
        fiche = textes["ressources"][ressource["titre"]]
        ressource["chapitres"] = fiche["chapitre"].split()
        phrases.append(fiche["texte"])
    return textes["notions"], ressources, phrases


def extraire(phrases, identifiant):
    import torch
    from transformers import AutoModel, AutoTokenizer

    tokenizer = AutoTokenizer.from_pretrained(identifiant)
    modele = AutoModel.from_pretrained(identifiant)
    modele.eval()
    vecteurs = []
    for debut in range(0, len(phrases), 16):
        lot = phrases[debut:debut + 16]
        entrees = tokenizer(lot, padding=True, truncation=True, max_length=64, return_tensors="pt")
        with torch.no_grad():
            sortie = modele(**entrees).last_hidden_state
            masque = entrees["attention_mask"].unsqueeze(-1)
            moyenne = (sortie * masque).sum(dim=1) / masque.sum(dim=1)
            vecteurs.extend(torch.nn.functional.normalize(moyenne, dim=1).tolist())
    return vecteurs


def sauvegarder(notions, ressources, vecteurs):
    nombre_notions = len(notions)
    index = {
        "modele": MODELE,
        "notions": {
            cle: {"chapitre": notion["chapitre"], "vecteur": vecteur}
            for (cle, notion), vecteur in zip(notions.items(), vecteurs[:nombre_notions], strict=True)
        },
        "ressources": [
            {**ressource, "vecteur": vecteur}
            for ressource, vecteur in zip(ressources, vecteurs[nombre_notions:], strict=True)
        ],
    }
    temporaire = DOSSIER / "vecteurs.tmp"
    temporaire.write_text(json.dumps(index, ensure_ascii=False), encoding="utf-8")
    temporaire.replace(DOSSIER / "vecteurs.json")


if __name__ == "__main__":
    options = argparse.ArgumentParser()
    options.add_argument("--modele-local", default=MODELE, help="Dossier local du modèle DistilBERT de base")
    arguments = options.parse_args()
    notions, ressources, phrases = charger_textes()
    sauvegarder(notions, ressources, extraire(phrases, arguments.modele_local))
    print(f"Vecteurs générés pour {len(notions)} notions et {len(ressources)} ressources.")
