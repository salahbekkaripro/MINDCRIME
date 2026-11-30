import { FormEvent, useEffect, useState } from "react";
import { consulterReseau, creerPartie, historique, verifierDeplacement } from "./api";
import { ReseauLieuxDto, StatutDeplacement, VerificationDeplacementDto } from "./types";

const RESEAU_DEMO = "MANOIR";

const LIBELLES: Record<StatutDeplacement, string> = {
  COMPATIBLE: "Compatible",
  INCOMPATIBLE: "Incompatible",
  NON_VERIFIABLE: "Non vérifiable"
};

/**
 * Parcours S3 (Alibi / D3-A). L'écran ne calcule rien : il envoie la saisie à l'API
 * et affiche le trajet minimal, la durée et le statut renvoyés par le moteur Java.
 */
export function DeplacementsApp() {
  const [reseau, setReseau] = useState<ReseauLieuxDto | null>(null);
  const [partieId, setPartieId] = useState<string>("");
  const [suspect, setSuspect] = useState("");
  const [lieuDepart, setLieuDepart] = useState("L5");
  const [heureDepart, setHeureDepart] = useState("20:00");
  const [lieuArrivee, setLieuArrivee] = useState("L3");
  const [heureArrivee, setHeureArrivee] = useState("20:10");
  const [resultat, setResultat] = useState<VerificationDeplacementDto | null>(null);
  const [verifications, setVerifications] = useState<VerificationDeplacementDto[]>([]);
  const [chargement, setChargement] = useState(false);
  const [erreur, setErreur] = useState<string | null>(null);

  useEffect(() => {
    consulterReseau(RESEAU_DEMO)
      .then(setReseau)
      .catch((e: unknown) => setErreur(e instanceof Error ? e.message : "Erreur inconnue"));
  }, []);

  const nom = (id: string) => reseau?.lieux.find((l) => l.id === id)?.nom ?? id;

  async function nouvellePartie() {
    setErreur(null);
    try {
      setPartieId(await creerPartie());
      setResultat(null);
      setVerifications([]);
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    }
  }

  async function soumettre(evenement: FormEvent) {
    evenement.preventDefault();
    setErreur(null);
    setChargement(true);
    try {
      const id = partieId || (await creerPartie());
      setPartieId(id);
      const verification = await verifierDeplacement(id, {
        reseauId: RESEAU_DEMO,
        suspect: suspect.trim() || undefined,
        lieuDepart,
        heureDepart,
        lieuArrivee,
        heureArrivee
      });
      setResultat(verification);
      setVerifications(await historique(id));
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    } finally {
      setChargement(false);
    }
  }

  return (
    <div className="container">
      <header>
        <h1>MINDCRIME — Vérifier un déplacement</h1>
        <p>Mode Alibi · D3-A · Plus court trajet (Dijkstra) dans un réseau de lieux de démonstration</p>
      </header>

      {erreur && <div className="error">{erreur}</div>}

      <section className="panel">
        <h2>Réseau « {reseau?.nom ?? RESEAU_DEMO} »</h2>
        {reseau ? (
          <>
            <p className="note">
              {reseau.complet
                ? "Toutes les liaisons directes existantes sont listées."
                : "Réseau incomplet : une liaison non listée peut exister."}{" "}
              « ? » : liaison existante dont la durée est inconnue.
            </p>
            <table className="liaisons">
              <thead>
                <tr>
                  <th>De</th>
                  <th>Vers</th>
                  <th>Durée minimale</th>
                </tr>
              </thead>
              <tbody>
                {reseau.liaisons.map((l) => (
                  <tr key={`${l.lieuA}-${l.lieuB}`}>
                    <td>{nom(l.lieuA)}</td>
                    <td>{nom(l.lieuB)}</td>
                    <td>{l.dureeMinutes === null ? "?" : `${l.dureeMinutes} min`}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </>
        ) : (
          <p>Chargement du réseau…</p>
        )}
      </section>

      <section className="panel">
        <h2>Déplacement déclaré</h2>
        <p className="note">
          Partie : {partieId || "créée automatiquement à la première vérification"}{" "}
          <button type="button" className="secondary" onClick={nouvellePartie}>
            Nouvelle partie
          </button>
        </p>
        <form className="formulaire-deplacement" onSubmit={soumettre}>
          <label>
            Suspect (facultatif)
            <input value={suspect} maxLength={128} onChange={(e) => setSuspect(e.target.value)} />
          </label>
          <label>
            Lieu de départ
            <select value={lieuDepart} onChange={(e) => setLieuDepart(e.target.value)}>
              {reseau?.lieux.map((l) => (
                <option key={l.id} value={l.id}>
                  {l.nom}
                </option>
              ))}
            </select>
          </label>
          <label>
            Heure de départ
            <input type="time" required value={heureDepart} onChange={(e) => setHeureDepart(e.target.value)} />
          </label>
          <label>
            Lieu d'arrivée
            <select value={lieuArrivee} onChange={(e) => setLieuArrivee(e.target.value)}>
              {reseau?.lieux.map((l) => (
                <option key={l.id} value={l.id}>
                  {l.nom}
                </option>
              ))}
            </select>
          </label>
          <label>
            Heure d'arrivée
            <input type="time" required value={heureArrivee} onChange={(e) => setHeureArrivee(e.target.value)} />
          </label>
          <button type="submit" disabled={chargement || !reseau}>
            {chargement ? "Vérification…" : "Vérifier le déplacement"}
          </button>
        </form>
      </section>

      {resultat && (
        <section className="panel">
          <h2>
            Résultat <span className={`statut statut-${resultat.statut}`}>{LIBELLES[resultat.statut]}</span>
          </h2>
          <p>{resultat.motif}</p>
          <ul>
            <li>Temps disponible : {resultat.tempsDisponibleMinutes} min</li>
            <li>
              Trajet minimal connu :{" "}
              {resultat.trajetMinimal
                ? `${resultat.trajetMinimal.etapes.map((e) => e.nom).join(" → ")} (${resultat.trajetMinimal.dureeMinutes} min)`
                : "aucun trajet de durée entièrement connue"}
            </li>
            {resultat.borneInferieureMinutes !== null &&
              resultat.borneInferieureMinutes !== resultat.trajetMinimal?.dureeMinutes && (
                <li>Durée minimale possible (durées inconnues comptées 0) : {resultat.borneInferieureMinutes} min</li>
              )}
          </ul>
          <p className="note">Un déplacement compatible n'est pas une preuve que la déclaration est vraie.</p>
        </section>
      )}

      {verifications.length > 0 && (
        <section className="panel">
          <h2>Vérifications enregistrées pour cette partie</h2>
          <table className="liaisons">
            <thead>
              <tr>
                <th>Suspect</th>
                <th>Départ</th>
                <th>Arrivée</th>
                <th>Statut</th>
              </tr>
            </thead>
            <tbody>
              {verifications.map((v) => (
                <tr key={v.id}>
                  <td>{v.suspect ?? "—"}</td>
                  <td>
                    {nom(v.lieuDepart)} à {v.heureDepart}
                  </td>
                  <td>
                    {nom(v.lieuArrivee)} à {v.heureArrivee}
                  </td>
                  <td>
                    <span className={`statut statut-${v.statut}`}>{LIBELLES[v.statut]}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </div>
  );
}
