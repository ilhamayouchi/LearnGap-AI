import { Atom, ChartColumn, ClipboardList, Languages, Laptop, PenLine, Sigma, TriangleRight } from "lucide-react";

const couleurs = {
  Calcul: ["violet", Sigma, "½"],
  Géométrie: ["menthe", TriangleRight, "△"],
  Algèbre: ["bleu", ClipboardList, "x"],
  Statistiques: ["ambre", ChartColumn, "▥"],
};
export const matieres = {
  "Mathématiques": ["violet", Sigma, "½"],
  Informatique: ["bleu", Laptop, "01"],
  Physique: ["menthe", Atom, "v"],
  Anglais: ["ambre", Languages, "EN"],
  Français: ["rose", PenLine, "Aa"],
};
export function styleCours(cours) {
  return couleurs[cours.chapitre] || matieres[cours.matiere] || couleurs.Calcul;
}
