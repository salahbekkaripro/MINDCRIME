import { useState, useEffect } from 'react';

type Hypothese = { affectations: Record<string, string> };
const raisonsPubliques = {
  DECLARATIONS_CONTRADICTOIRES: 'Les faits retenus se contredisent : aucune conclusion certaine ne peut être établie.',
  INFORMATIONS_INSUFFISANTES: 'Les informations disponibles ne permettent pas de trancher.',
  HORAIRE_INCONNU: 'L’heure de départ est inconnue.',
  VERIFICATION_LOGIQUE_INDISPONIBLE: 'La cohérence des déclarations reste à vérifier.',
  VERIFICATION_TEMPORELLE_INDISPONIBLE: 'La vérification des déplacements est indisponible.'
};
export type Analyse = {
  partieId: string; revision: number; exhaustive: boolean; coupableUnique: boolean;
  conclusion: 'AUCUN_SCENARIO' | 'SCENARIO_UNIQUE' | 'PLUSIEURS_SCENARIOS' | 'INDETERMINE';
  compatibles: Hypothese[]; nonResolus: (Hypothese & { raisons?: (keyof typeof raisonsPubliques)[] })[];
  eliminations: { hypothese: Hypothese; motifs: { regleId: string; description: string; indices: string[] }[] }[];
};
const titres = {
  AUCUN_SCENARIO: 'Aucun scénario compatible',
  SCENARIO_UNIQUE: 'Un seul scénario compatible',
  PLUSIEURS_SCENARIOS: 'Plusieurs scénarios compatibles',
  INDETERMINE: 'Conclusion indéterminée'
};
function libelle(h: Hypothese, noms: Record<string, string> = {}) {
  return Object.entries(h.affectations).map(([k, v]) => k + ' : ' + (noms[v] ?? v)).join(', ') || 'Tous les scénarios';
}

async function lire(partieId: string, method: 'GET' | 'POST', signal?: AbortSignal): Promise<Analyse | null> {
  const url = '/api/v1/parties/' + encodeURIComponent(partieId) + '/deduction';
  const r = await fetch(url, { method, signal, cache: 'no-store' });
  if (r.status === 204) return null;
  if (r.status === 404) throw new Error('Partie introuvable ou inaccessible.');
  if (r.status === 503) throw new Error('La source des parties est indisponible.');
  if (!r.ok) throw new Error("L’analyse n’a pas pu être chargée.");
  return r.json();
}

export function Deductions({ partieId, revision }: { partieId: string; revision?: number }) {
  return <VuePartie key={JSON.stringify([partieId, revision])} partieId={partieId}/>;
}

function VuePartie({ partieId }: { partieId: string }) {
  const [analyse, setAnalyse] = useState<Analyse | null>(null);
  const [erreur, setErreur] = useState('');
  const [occupe, setOccupe] = useState(true);
  useEffect(() => {
    const ctrl = new AbortController();
    lire(partieId, 'GET', ctrl.signal).then(setAnalyse).catch(e => {
      if (!ctrl.signal.aborted) setErreur(e.message);
    }).finally(() => { if (!ctrl.signal.aborted) setOccupe(false); });
    return () => ctrl.abort();
  }, [partieId]);

  async function calculer() {
    setOccupe(true); setErreur(''); setAnalyse(null);
    try { setAnalyse(await lire(partieId, 'POST')); }
    catch (e) { setErreur(e instanceof Error ? e.message : 'Erreur réseau.'); }
    finally { setOccupe(false); }
  }
  return <section>
    <h2>Déductions de la partie {partieId}</h2>
    <button disabled={occupe} onClick={calculer}>Analyser les indices</button>
    {erreur && <p role="alert">{erreur}</p>}
    <div aria-live="polite">{occupe ? <p>Chargement…</p> : analyse ? <Resultat analyse={analyse}/> :
      !erreur && <p>Aucune analyse enregistrée pour cette révision.</p>}</div>
  </section>;
}

export function Resultat({ analyse, noms = {} }: { analyse: Analyse; noms?: Record<string, string> }) {
  return <>
      <h3>{titres[analyse.conclusion]}</h3>
      <p>Révision {analyse.revision}{!analyse.exhaustive && ' · Recherche interrompue'}
        {analyse.coupableUnique && ' · Un seul suspect possible'}</p>
      {analyse.compatibles.length > 0 && <><h4>Scénarios compatibles</h4>
        <ul>{analyse.compatibles.map((h, i) => <li key={i}>{libelle(h, noms)}</li>)}</ul></>}
      {analyse.nonResolus.length > 0 && <><h4>Scénarios à vérifier</h4>
        <ul>{analyse.nonResolus.map((h, i) => <li key={i}>{libelle(h, noms)}
          <ul>{(h.raisons ?? ['INFORMATIONS_INSUFFISANTES']).map(r => <li key={r}>
            {raisonsPubliques[r] ?? raisonsPubliques.INFORMATIONS_INSUFFISANTES}</li>)}</ul>
        </li>)}</ul></>}
      {analyse.eliminations.length > 0 && <><h4>Hypothèses écartées</h4>
        <ul>{analyse.eliminations.map((e, i) => <li key={i}><strong>{libelle(e.hypothese, noms)}</strong>
          <ul>{e.motifs.map((m, j) => <li key={j}>{m.description} ({m.indices.join(', ')})</li>)}</ul>
        </li>)}</ul></>}
    </>;
}
