import { useEffect, useState } from "react";

export default function useAdresse() {
  const [adresse, setAdresse] = useState(() => window.location.hash.slice(1));
  useEffect(() => {
    function lire() {
      setAdresse(window.location.hash.slice(1));
      window.scrollTo(0, 0);
    }
    window.addEventListener("hashchange", lire);
    return () => window.removeEventListener("hashchange", lire);
  }, []);
  const [chemin, options] = adresse.split("?");
  const [page, id] = chemin.split("/");
  const parametres = new URLSearchParams(options);
  return [page, id, parametres.get("matiere") || "", parametres.get("retour")];
}
