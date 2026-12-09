import { useState } from "react";
import { accuserSuspect, consulterEnquete, creerPartie, genererEnquete } from "./api/enqueteApi";
import { AccusationResponse, EnqueteVisibleDto, NiveauDifficulte } from "./types/enquete";

const LIAISONS_MANOIR: Array<[string, string]> = [
  ["L1 Salon", "L2 Bibliotheque"],
  ["L1 Salon", "L4 Jardin"],
  ["L1 Salon", "L5 Bureau"],
  ["L2 Bibliotheque", "L3 Cuisine"],
  ["L2 Bibliotheque", "L5 Bureau"],
  ["L3 Cuisine", "L4 Jardin"],
  ["L3 Cuisine", "L6 Cave"],
  ["L5 Bureau", "L6 Cave"]
];

function budgetParDefaut(difficulte: NiveauDifficulte, nombreSuspects: number): number {
  return difficulte === "DIFFICILE" ? nombreSuspects - 1 : nombreSuspects;
}

export function App() {
  const [partieId, setPartieId] = useState<string>("");
  const [seedTexte, setSeedTexte] = useState<string>("42");
  const [nombreSuspects, setNombreSuspects] = useState<number>(5);
  const [difficulte, setDifficulte] = useState<NiveauDifficulte>("MOYEN");
  const [budgetTexte, setBudgetTexte] = useState<string>("");
  const [enquete, setEnquete] = useState<EnqueteVisibleDto | null>(null);
  const [suspectSelectionne, setSuspectSelectionne] = useState<string>("");
  const [accusation, setAccusation] = useState<AccusationResponse | null>(null);
  const [chargement, setChargement] = useState<boolean>(false);
  const [erreur, setErreur] = useState<string | null>(null);

  async function lancerNouvelleEnquete() {
    setErreur(null);
    setAccusation(null);
    setChargement(true);
    try {
      let idCourant = partieId;
      if (!idCourant) {
        const nouvellePartie = await creerPartie();
        idCourant = nouvellePartie.partieId;
        setPartieId(idCourant);
      }
      const seed = seedTexte.trim() === "" ? undefined : Number(seedTexte);
      if (seed !== undefined && (!Number.isInteger(seed) || Number.isNaN(seed))) {
        throw new Error("La graine (seed) doit etre un entier valide.");
      }
      const budgetIndicesMax = budgetTexte.trim() === "" ? undefined : Number(budgetTexte);
      if (
        budgetIndicesMax !== undefined &&
        (!Number.isInteger(budgetIndicesMax) || budgetIndicesMax < 1 || budgetIndicesMax > 24)
      ) {
        throw new Error("Le budget d'indices doit etre un entier entre 1 et 24.");
      }
      const resultat = await genererEnquete(idCourant, {
        seed,
        nombreSuspects,
        difficulte,
        budgetIndicesMax
      });
      setEnquete(resultat);
      setSuspectSelectionne(resultat.suspects[0]?.id ?? "");
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    } finally {
      setChargement(false);
    }
  }

  async function rechargerDepuisApi() {
    if (!partieId || !enquete) {
      return;
    }
    setErreur(null);
    setChargement(true);
    try {
      const rechargee = await consulterEnquete(partieId, enquete.id);
      setEnquete(rechargee);
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    } finally {
      setChargement(false);
    }
  }

  async function reinitialiserPartie() {
    setErreur(null);
    setAccusation(null);
    setChargement(true);
    try {
      const nouvellePartie = await creerPartie();
      setPartieId(nouvellePartie.partieId);
      setEnquete(null);
      setSuspectSelectionne("");
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    } finally {
      setChargement(false);
    }
  }

  async function soumettreAccusation() {
    if (!partieId || !enquete || !suspectSelectionne) {
      return;
    }
    setErreur(null);
    setChargement(true);
    try {
      const reponse = await accuserSuspect(partieId, enquete.id, {
        suspectId: suspectSelectionne
      });
      setAccusation(reponse);
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    } finally {
      setChargement(false);
    }
  }

  const defautBudget = budgetParDefaut(difficulte, nombreSuspects);

  return (
    <div className="container">
      <header>
        <h1>MINDCRIME — Parcours S1 (D1)</h1>
        <p>
          Generation parametree par difficulte et budget d&apos;indices (Branch-and-Bound), puis verification
          d&apos;accusation sans divulgation du coupable.
        </p>
      </header>

      <section className="panel">
        <div className="controls">
          <div className="field">
            <label htmlFor="seed">Graine (seed, optionnelle)</label>
            <input
              id="seed"
              type="text"
              value={seedTexte}
              onChange={(e) => setSeedTexte(e.target.value)}
              placeholder="ex. 42"
            />
          </div>

          <div className="field">
            <label htmlFor="suspects">Nombre de suspects</label>
            <select
              id="suspects"
              value={nombreSuspects}
              onChange={(e) => setNombreSuspects(Number(e.target.value))}
            >
              <option value={3}>3 suspects</option>
              <option value={4}>4 suspects</option>
              <option value={5}>5 suspects</option>
              <option value={6}>6 suspects</option>
            </select>
          </div>

          <div className="field">
            <label htmlFor="difficulte">Difficulte</label>
            <select
              id="difficulte"
              value={difficulte}
              onChange={(e) => setDifficulte(e.target.value as NiveauDifficulte)}
            >
              <option value="FACILE">FACILE (alibis directs + indice materiel)</option>
              <option value="MOYEN">MOYEN (equilibre alibis et graphe)</option>
              <option value="DIFFICILE">DIFFICILE (deduction graphe, budget serre)</option>
            </select>
          </div>

          <div className="field">
            <label htmlFor="budget">Budget max d&apos;indices (optionnel)</label>
            <input
              id="budget"
              type="number"
              min={1}
              max={24}
              value={budgetTexte}
              onChange={(e) => setBudgetTexte(e.target.value)}
              placeholder={`Defaut : ${defautBudget}`}
            />
          </div>

          <button onClick={lancerNouvelleEnquete} disabled={chargement}>
            {chargement ? "Generation..." : "Generer l'enquete"}
          </button>

          <button className="secondary" onClick={reinitialiserPartie} disabled={chargement}>
            Nouvelle partie
          </button>

          {enquete && (
            <button className="secondary" onClick={rechargerDepuisApi} disabled={chargement}>
              Recharger via GET
            </button>
          )}
        </div>

        {partieId && (
          <div className="meta">
            <span className="badge">Partie : {partieId}</span>
            {enquete && <span className="badge">Enquete : {enquete.id}</span>}
            {enquete && <span className="badge">Seed : {enquete.seed}</span>}
            {enquete && <span className="badge accent">Difficulte : {enquete.difficulte}</span>}
            {enquete && (
              <span className="badge">
                Budget : {enquete.indicesVisibles.length} / {enquete.budgetIndicesMax} indices
              </span>
            )}
            {enquete && <span className="badge accent">Score cognitif : {enquete.scoreDifficulte}</span>}
            {enquete && <span className="badge ok">Statut : {enquete.statutUnicite}</span>}
          </div>
        )}
      </section>

      {erreur && <div className="error">{erreur}</div>}

      {enquete && (
        <>
          <section className="panel">
            <h2>Contexte du crime</h2>
            <p>
              Un crime a ete commis dans le lieu <strong>{enquete.crime.lieuNom}</strong> ({enquete.crime.lieuId})
              au creneau <strong>{enquete.crime.creneauLibelle}</strong>.
            </p>
            <div className="meta">
              {enquete.lieux.map((lieu) => (
                <span key={lieu.id} className="badge">
                  {lieu.id} — {lieu.nom}
                </span>
              ))}
            </div>
            <p className="liaisons">
              <strong>Liaisons directes (1 creneau) :</strong>{" "}
              {LIAISONS_MANOIR.map(([a, b]) => `${a} ↔ ${b}`).join(" · ")}
            </p>
          </section>

          <section className="panel">
            <h2>Suspects ({enquete.suspects.length})</h2>
            <div className="grid">
              {enquete.suspects.map((suspect) => (
                <div key={suspect.id} className="card">
                  <h3>
                    {suspect.nom} ({suspect.id})
                  </h3>
                  <p>{suspect.profil}</p>
                </div>
              ))}
            </div>
          </section>

          <section className="panel">
            <h2>Indices visibles ({enquete.indicesVisibles.length})</h2>
            <div className="indice-list">
              {enquete.indicesVisibles.map((indice) => (
                <div key={indice.id} className="indice-item">
                  <div className="indice-header">
                    <span>
                      <strong>{indice.id}</strong> — {indice.type}
                    </span>
                    <span>
                      Suspect {indice.suspectId} | Lieu {indice.lieuId} | {indice.creneauLibelle}
                    </span>
                  </div>
                  <div>{indice.description}</div>
                </div>
              ))}
            </div>
          </section>

          <section className="panel">
            <h2>Accuser un suspect</h2>
            <div className="controls">
              <div className="field">
                <label htmlFor="accusation">Suspect designe</label>
                <select
                  id="accusation"
                  value={suspectSelectionne}
                  onChange={(e) => setSuspectSelectionne(e.target.value)}
                >
                  {enquete.suspects.map((suspect) => (
                    <option key={suspect.id} value={suspect.id}>
                      {suspect.nom} ({suspect.id})
                    </option>
                  ))}
                </select>
              </div>
              <button onClick={soumettreAccusation} disabled={chargement || !suspectSelectionne}>
                Soumettre l&apos;accusation
              </button>
            </div>
            {accusation && (
              <div className={accusation.correct ? "success" : "warning"}>
                <strong>{accusation.correct ? "Bonne reponse" : "Mauvaise piste"} :</strong> {accusation.message}
              </div>
            )}
          </section>
        </>
      )}
    </div>
  );
}