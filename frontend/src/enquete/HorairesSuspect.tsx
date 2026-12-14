import { useState } from 'react';
import type { EtapeEmploiDuTempsDto } from '../chronologies/types';
import type { Etat } from './ClientEnquete';

type Props = {
  etat: Etat;
  occupe: boolean;
  verifier: (suspect: string, etapes: EtapeEmploiDuTempsDto[]) => Promise<void>;
};

export function HorairesSuspect({ etat, occupe, verifier }: Props) {
  const nouvelleEtape = (): EtapeEmploiDuTempsDto => ({
    lieuId: etat.lieux[0].id, arriveeAuPlusTot: '20:00', arriveeAuPlusTard: '22:00', dureeSurPlaceMinutes: 0,
  });
  const [suspect, setSuspect] = useState(etat.suspects[0].id);
  const [etapes, setEtapes] = useState(() => [nouvelleEtape(), nouvelleEtape()]);
  function modifier(index: number, champs: Partial<EtapeEmploiDuTempsDto>) {
    setEtapes(liste => liste.map((e, i) => i === index ? { ...e, ...champs } : e));
  }
  return <section><h3>Vérifier un emploi du temps</h3>
    <form onSubmit={e => { e.preventDefault(); void verifier(suspect, etapes); }}>
      <label>Suspect de l’emploi du temps<select value={suspect} onChange={e => setSuspect(e.target.value)}>
        {etat.suspects.map(s => <option key={s.id} value={s.id}>{s.nom}</option>)}</select></label>
      {etapes.map((etape, i) => <fieldset key={i}><legend>Étape {i + 1}</legend>
        <label>Lieu<select value={etape.lieuId} onChange={e => modifier(i, { lieuId: e.target.value })}>
          {etat.lieux.map(l => <option key={l.id} value={l.id}>{l.nom}</option>)}</select></label>
        <label>Arrivée au plus tôt<input required type="time" value={etape.arriveeAuPlusTot}
          onChange={e => modifier(i, { arriveeAuPlusTot: e.target.value })}/></label>
        <label>Arrivée au plus tard<input required type="time" min={etape.arriveeAuPlusTot} value={etape.arriveeAuPlusTard}
          onChange={e => modifier(i, { arriveeAuPlusTard: e.target.value })}/></label>
        <label>Durée sur place (min)<input required type="number" min="0" max="720" value={etape.dureeSurPlaceMinutes}
          onChange={e => modifier(i, { dureeSurPlaceMinutes: Number(e.target.value) })}/></label>
        <button type="button" disabled={etapes.length === 1} onClick={() => setEtapes(liste => liste.filter((_, n) => n !== i))}>Retirer cette étape</button>
      </fieldset>)}
      <button type="button" disabled={etapes.length >= 20} onClick={() => setEtapes(liste => [...liste, nouvelleEtape()])}>Ajouter une étape</button>
      <button disabled={occupe}>Vérifier l’emploi du temps</button>
    </form>
    {etat.emploisDuTemps.map(v => <details key={v.id}><summary>{etat.suspects.find(s => s.id === v.suspect)?.nom} · {v.statut}</summary>
      <p>{v.motif}</p><ol>{v.etapes.map(e => <li key={e.ordre}>{e.lieuNom} · {e.motif}</li>)}</ol>
    </details>)}
  </section>;
}
