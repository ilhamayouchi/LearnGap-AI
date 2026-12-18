import { ArrowRight, UserRound } from "lucide-react";
import { href } from "../format";

export default function Invitation({ vers }) {
  return (
    <section className="card vide">
      <UserRound size={28} />
      <h1>Connecte-toi pour continuer</h1>
      <p>Ton compte conserve ta progression, tes scores et tes parcours de révision.</p>
      <a className="btn" href={href(vers)}>Se connecter <ArrowRight size={17} /></a>
    </section>
  );
}
