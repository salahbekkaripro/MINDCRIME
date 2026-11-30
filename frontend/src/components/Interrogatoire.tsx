import { useEffect, useState } from "react";
import { creerPartie } from "../api/enqueteApi";
import { chargerScenario, listerDeclarations, poserQuestion } from "../api/interrogatoireApi";
import { DeclarationDto, ScenarioVisibleDto } from "../types/interrogatoire";

/** Parcours S4 (D4) : interroger un suspect qui ment sans se contredire. */
export function Interrogatoire() {
  const [scenario, setScenario] = useState<ScenarioVisibleDto | null>(null);
  const [partieId, setPartieId] = useState<string>("");
  const [suspectId, setSuspectId] = useState<string>("");
  const [instant, setInstant] = useState<number>(0);
  const [preuvesRevelees, setPreuvesRevelees] = useState<string[]>([]);
  const [preuvesTransmises, setPreuvesTransmises] = useState<string[]>([]);
  const [declarations, setDeclarations] = useState<DeclarationDto[]>([]);
  const [erreur, setErreur] = useState<string | null>(null);
  const [chargement, setChargement] = useState<boolean>(false);

  useEffect(() => {
    chargerScenario()
      .then((s) => {
        setScenario(s);
        setSuspectId(s.suspects[0]?.id ?? "");
        setInstant(s.instants[0]?.minutes ?? 0);
      })
      .catch((e: unknown) => setErreur(e instanceof Error ? e.message : "Erreur inconnue"));
  }, []);

  async function nouvellePartie() {
    setErreur(null);
    setChargement(true);
    try {
      const partie = await creerPartie();
      setPartieId(partie.partieId);
      setDeclarations([]);
      setPreuvesRevelees([]);
      setPreuvesTransmises([]);
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    } finally {
      setChargement(false);
    }
  }

  async function interroger() {
    if (!partieId) {
      return;
    }
    setErreur(null);
    setChargement(true);
    try {
      await poserQuestion(partieId, { suspectId, instant, preuvesRevelees });
      setPreuvesTransmises(actuelles => [...new Set([...actuelles, ...preuvesRevelees])]);
      setDeclarations(await listerDeclarations(partieId));
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    } finally {
      setChargement(false);
    }
  }

  function basculerPreuve(id: string) {
    setPreuvesRevelees((actuelles) =>
      actuelles.includes(id) ? actuelles.filter((p) => p !== id) : [...actuelles, id]
    );
  }

  function nomSuspect(id: string): string {
    return scenario?.suspects.find((s) => s.id === id)?.nom ?? id;
  }

  if (!scenario) {
    return erreur ? <div className="error">{erreur}</div> : null;
  }

  return (
    <div className="container">
      <header>
        <h1>MINDCRIME — Interrogatoire (D4)</h1>
        <p>
          Crime dans le lieu <strong>{scenario.lieuCrime}</strong> a <strong>{scenario.instantCrimeLibelle}</strong>.
          Les innocents disent la verite ; le coupable ment sans jamais se contredire.
        </p>
      </header>

      <section className="panel">
        <div className="controls">
          <button onClick={nouvellePartie} disabled={chargement}>
            Nouvelle partie
          </button>

          <div className="field">
            <label htmlFor="suspect">Suspect</label>
            <select id="suspect" value={suspectId} onChange={(e) => setSuspectId(e.target.value)}>
              {scenario.suspects.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.nom}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="instant">Ou etiez-vous a…</label>
            <select id="instant" value={instant} onChange={(e) => setInstant(Number(e.target.value))}>
              {scenario.instants.map((i) => (
                <option key={i.minutes} value={i.minutes}>
                  {i.libelle}
                </option>
              ))}
            </select>
          </div>

          <button onClick={interroger} disabled={chargement || !partieId}>
            Interroger
          </button>
        </div>

        {partieId && (
          <div className="meta">
            <span className="badge">Partie : {partieId}</span>
          </div>
        )}
      </section>

      {erreur && <div className="error">{erreur}</div>}

      <section className="panel">
        <h2>Preuves a reveler au suspect</h2>
        <p>Une preuve transmise reste révélée pour toute cette partie.</p>
        <div className="indice-list">
          {scenario.preuves.map((p) => (
            <label key={p.id} className="indice-item">
              <input
                type="checkbox"
                checked={preuvesRevelees.includes(p.id)}
                disabled={preuvesTransmises.includes(p.id)}
                onChange={() => basculerPreuve(p.id)}
              />{" "}
              <strong>{p.id}</strong> ({nomSuspect(p.suspectId)}) — {p.description}
            </label>
          ))}
        </div>
      </section>

      <section className="panel">
        <h2>Declarations ({declarations.length})</h2>
        <div className="indice-list">
          {declarations.map((d, index) => (
            <div key={index} className="indice-item">
              <div className="indice-header">
                <strong>{nomSuspect(d.suspectId)}</strong>
                <span>{d.instantLibelle}</span>
              </div>
              <div>{d.texte}</div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
