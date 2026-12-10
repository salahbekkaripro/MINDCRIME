import { useEffect, useState } from "react";
import { chargerScenarioAlibi, demarrerAlibi, repondreAlibi } from "../api/alibiApi";
import { PartieAlibiDto, ScenarioAlibiDto } from "../types/alibi";

/** Parcours D4-B (mode Alibi) : le joueur incarne le coupable et répond au détective. */
export function Alibi() {
  const [scenario, setScenario] = useState<ScenarioAlibiDto | null>(null);
  const [partie, setPartie] = useState<PartieAlibiDto | null>(null);
  const [lieu, setLieu] = useState<string>("");
  const [erreur, setErreur] = useState<string | null>(null);
  const [chargement, setChargement] = useState<boolean>(false);

  useEffect(() => {
    chargerScenarioAlibi()
      .then((s) => {
        setScenario(s);
        setLieu(s.lieux[0] ?? "");
      })
      .catch((e: unknown) => setErreur(e instanceof Error ? e.message : "Erreur inconnue"));
  }, []);

  async function executer(action: () => Promise<PartieAlibiDto>) {
    setErreur(null);
    setChargement(true);
    try {
      setPartie(await action());
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    } finally {
      setChargement(false);
    }
  }

  if (!scenario) {
    return erreur ? <div className="error">{erreur}</div> : null;
  }

  const enCours = partie?.statut === "EN_COURS";

  return (
    <div className="container">
      <header>
        <h1>MINDCRIME — Mode Alibi (D4-B)</h1>
        <p>
          Vous incarnez <strong>{scenario.suspectNom}</strong>, coupable du crime commis dans
          la <strong>{scenario.lieuCrime}</strong> à <strong>{scenario.instantCrimeLibelle}</strong>.
          Le détective va vous poser {scenario.nombreQuestions} questions. Il cache des preuves :
          une seule réponse qui les contredit, ou qui contredit vos réponses précédentes, et vous êtes démasqué.
        </p>
      </header>

      <section className="panel">
        <h2>Votre vrai emploi du temps (vous seul le connaissez)</h2>
        <div className="indice-list">
          {scenario.emploiDuTemps.map((m) => (
            <div key={m.instant} className="indice-item">
              <div className="indice-header">
                <strong>{m.instantLibelle}</strong>
                <span>{m.lieuId}</span>
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="panel">
        <div className="controls">
          <button onClick={() => executer(demarrerAlibi)} disabled={chargement}>
            {partie ? "Rejouer" : "Commencer l'interrogatoire"}
          </button>
        </div>

        {partie && enCours && (
          <div className="controls">
            <div className="field">
              <label htmlFor="lieu-alibi">
                Détective : « Où étiez-vous à {partie.questionLibelle} ? »
              </label>
              <select id="lieu-alibi" value={lieu} onChange={(e) => setLieu(e.target.value)}>
                {scenario.lieux.map((l) => (
                  <option key={l} value={l}>{l}</option>
                ))}
              </select>
            </div>
            <button onClick={() => executer(() => repondreAlibi(partie.partieId, lieu))} disabled={chargement}>
              Répondre
            </button>
          </div>
        )}

        {partie && (
          <div className="meta">
            <span className="badge">Questions restantes : {partie.questionsRestantes}</span>
            {enCours && (
              <span className="badge">
                Le détective estime à {partie.probabiliteDemasquerPourcent} % ses chances de vous démasquer
              </span>
            )}
          </div>
        )}
      </section>

      {erreur && <div className="error">{erreur}</div>}

      {partie && partie.statut !== "EN_COURS" && (
        <section className="panel">
          <h2>{partie.statut === "DEMASQUE" ? "Démasqué !" : "Relâché faute de preuve"}</h2>
          <p>{partie.verdict}</p>
        </section>
      )}

      {partie && (
        <section className="panel">
          <h2>Vos réponses ({partie.reponses.length})</h2>
          <div className="indice-list">
            {partie.reponses.map((r) => (
              <div key={r.instant} className="indice-item">
                <div className="indice-header">
                  <strong>{r.instantLibelle}</strong>
                  <span>{r.lieuId}</span>
                </div>
              </div>
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
