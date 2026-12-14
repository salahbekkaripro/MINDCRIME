import { useEffect, useState } from "react";
import { accuser, consulterAffaire, consulterReseau, creerPartie, verifierEmploiDuTemps } from "./api";
import {
  AccusationDto,
  AffaireChronometreeDto,
  ReseauLieuxDto,
  StatutDeplacement,
  VerificationEmploiDuTempsDto
} from "./types";

const AFFAIRE = "MANOIR-ALIBIS";

const LIBELLES: Record<StatutDeplacement, string> = {
  COMPATIBLE: "Compatible",
  INCOMPATIBLE: "Incompatible",
  NON_VERIFIABLE: "Non vérifiable"
};

/**
 * D3-B, affaire chronométrée. L'écran affiche les emplois du temps déclarés, envoie chacun à l'API pour
 * vérification et transmet l'accusation du joueur. Aucun calcul n'est fait dans le navigateur.
 */
export function EmploisDuTempsApp() {
  const [affaire, setAffaire] = useState<AffaireChronometreeDto | null>(null);
  const [reseau, setReseau] = useState<ReseauLieuxDto | null>(null);
  const [partieId, setPartieId] = useState("");
  const [resultats, setResultats] = useState<Record<string, VerificationEmploiDuTempsDto>>({});
  const [accuse, setAccuse] = useState("");
  const [accusation, setAccusation] = useState<AccusationDto | null>(null);
  const [enCours, setEnCours] = useState<string | null>(null);
  const [erreur, setErreur] = useState<string | null>(null);

  useEffect(() => {
    consulterAffaire(AFFAIRE)
      .then(async (a) => {
        setAffaire(a);
        setReseau(await consulterReseau(a.reseauId));
      })
      .catch((e: unknown) => setErreur(e instanceof Error ? e.message : "Erreur inconnue"));
  }, []);

  const nom = (id: string) => reseau?.lieux.find((l) => l.id === id)?.nom ?? id;

  async function partie(): Promise<string> {
    if (partieId) {
      return partieId;
    }
    const id = await creerPartie();
    setPartieId(id);
    return id;
  }

  async function verifier(code: string) {
    if (!affaire) return;
    const suspect = affaire.suspects.find((s) => s.code === code)!;
    setErreur(null);
    setEnCours(code);
    try {
      const resultat = await verifierEmploiDuTemps(await partie(), affaire.reseauId, suspect.nom, suspect.etapes);
      setResultats((r) => ({ ...r, [code]: resultat }));
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    } finally {
      setEnCours(null);
    }
  }

  async function soumettreAccusation() {
    if (!affaire || !accuse) return;
    setErreur(null);
    try {
      setAccusation(await accuser(await partie(), affaire.id, accuse));
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    }
  }

  return (
    <div className="container">
      <header>
        <h1>MINDCRIME — Emplois du temps</h1>
        <p>D3-B · Vérifier toute la soirée d'un suspect : trajets les plus courts (Dijkstra), fenêtres horaires et attente</p>
      </header>

      {erreur && <div className="error">{erreur}</div>}

      {affaire && (
        <section className="panel">
          <h2>{affaire.nom}</h2>
          <p>{affaire.description}</p>
          <p className="note">
            Partie : {partieId || "créée à la première vérification"} · Plan « {reseau?.nom ?? affaire.reseauId} » :
            les durées sont visibles sur la page Déplacements.
          </p>
        </section>
      )}

      {affaire?.suspects.map((suspect) => {
        const resultat = resultats[suspect.code];
        return (
          <section className="panel" key={suspect.code}>
            <h2>
              {suspect.nom}
              {resultat && <span className={`statut statut-${resultat.statut}`}>{LIBELLES[resultat.statut]}</span>}
            </h2>
            <table className="liaisons">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Lieu</th>
                  <th>Arrivée déclarée</th>
                  <th>Sur place</th>
                  {resultat && <th>Arrivée calculée</th>}
                  {resultat && <th>Verdict</th>}
                </tr>
              </thead>
              <tbody>
                {suspect.etapes.map((etape, i) => {
                  const verifiee = resultat?.etapes.find((e) => e.ordre === i + 1);
                  return (
                    <tr key={i}>
                      <td>{i + 1}</td>
                      <td>{nom(etape.lieuId)}</td>
                      <td>
                        {etape.arriveeAuPlusTot === etape.arriveeAuPlusTard
                          ? etape.arriveeAuPlusTot
                          : `entre ${etape.arriveeAuPlusTot} et ${etape.arriveeAuPlusTard}`}
                      </td>
                      <td>{etape.dureeSurPlaceMinutes} min</td>
                      {resultat && (
                        <td>
                          {verifiee
                            ? verifiee.arriveeProuvee ??
                              (verifiee.arriveeMinimale ? `au mieux ${verifiee.arriveeMinimale}` : "—")
                            : "non évaluée"}
                          {verifiee?.attenteMinutes ? ` (+${verifiee.attenteMinutes} min d'attente)` : ""}
                        </td>
                      )}
                      {resultat && (
                        <td title={verifiee?.motif}>
                          {verifiee ? (
                            <span className={`statut statut-${verifiee.statut}`}>{LIBELLES[verifiee.statut]}</span>
                          ) : (
                            "—"
                          )}
                        </td>
                      )}
                    </tr>
                  );
                })}
              </tbody>
            </table>
            {resultat && <p>{resultat.motif}</p>}
            <button type="button" onClick={() => verifier(suspect.code)} disabled={enCours !== null}>
              {enCours === suspect.code ? "Vérification…" : "Vérifier cet emploi du temps"}
            </button>
          </section>
        );
      })}

      {affaire && (
        <section className="panel">
          <h2>Accusation</h2>
          <p className="note">Qui a donné un emploi du temps physiquement impossible ?</p>
          <div className="formulaire-deplacement">
            <label>
              Suspect
              <select value={accuse} onChange={(e) => setAccuse(e.target.value)}>
                <option value="">— choisir —</option>
                {affaire.suspects.map((s) => (
                  <option key={s.code} value={s.code}>
                    {s.nom}
                  </option>
                ))}
              </select>
            </label>
            <button type="button" onClick={soumettreAccusation} disabled={!accuse}>
              Accuser
            </button>
          </div>
          {accusation && (
            <p className={`statut statut-${accusation.correct ? "COMPATIBLE" : "INCOMPATIBLE"}`}>{accusation.message}</p>
          )}
        </section>
      )}
    </div>
  );
}
