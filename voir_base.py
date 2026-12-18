"""Affiche le catalogue, les comptes et les inscriptions en lecture seule."""
import sqlite3
from pathlib import Path


def main():
    fichier = Path(__file__).resolve().parent / "donnees-locales" / "learngap.sqlite"
    if not fichier.is_file():
        raise SystemExit("Lance LearnGap une première fois pour créer la base SQLite.")

    with sqlite3.connect(fichier.as_uri() + "?mode=ro", uri=True) as base:
        print(f"Base ouverte en lecture seule\n{fichier}\n")
        catalogue = base.execute("""
            SELECT c.id, c.titre, c.matiere,
                   (SELECT count(*) FROM lecons l WHERE l.cours_id = c.id),
                   (SELECT count(*) FROM questions q WHERE q.cours_id = c.id)
            FROM cours c
            WHERE c.archive = 0
            ORDER BY c.position, c.id
        """).fetchall()
        print(f"Cours ({len(catalogue)})")
        print(f"Leçons ({sum(c[3] for c in catalogue)}) · Questions ({sum(c[4] for c in catalogue)})")
        for identifiant, titre, matiere, nb_lecons, nb_questions in catalogue:
            print(f"  {titre} [{identifiant}] · {matiere} · {nb_lecons} leçons · {nb_questions} questions")

        comptes = base.execute("SELECT nom, email FROM comptes ORDER BY nom, email").fetchall()
        print(f"\nComptes ({len(comptes)})")
        for nom, email in comptes:
            print(f"  {nom} · {email}")

        inscriptions = base.execute("""
            SELECT email, cours_id, inscrit_le, json_array_length(lecons_lues),
                   json_extract(resultat_quiz, '$.pourcentage')
            FROM inscriptions
            ORDER BY email, cours_id
        """).fetchall()
        print(f"\nInscriptions ({len(inscriptions)})")
        for email, cours, date, lues, score in inscriptions:
            quiz = f"{score} %" if score is not None else "à passer"
            print(f"  {email} · {cours} · {date} · {lues} leçons lues · quiz {quiz}")


if __name__ == "__main__":
    main()
