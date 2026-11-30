import { useState } from 'react';
import { Resultat, type Analyse } from './Deductions';

const etapes = {
  avant: 'Joueur 1 · avant l’interrogatoire',
  apres: 'Joueur 1 · après l’interrogatoire',
  'autre-joueur': 'Joueur 2 · au même moment'
};
type Etape = keyof typeof etapes;

export function InterrogatoireExemple() {
  const [vue, setVue] = useState<{ etape: Etape; analyse: Analyse } | null>(null);
  const [occupe, setOccupe] = useState(false);
  const [erreur, setErreur] = useState('');
  async function ouvrir(etape: Etape) {
    setOccupe(true); setVue(null); setErreur('');
    try {
      const r = await fetch('/api/exemples/d5/interrogatoire/' + etape, { method: 'POST', cache: 'no-store' });
      if (!r.ok) throw new Error('Exemple indisponible.');
      setVue({ etape, analyse: await r.json() });
    } catch { setErreur('La démonstration locale est indisponible.'); }
    finally { setOccupe(false); }
  }
  return <section><h2>Un interrogatoire, deux joueurs</h2>
    <p>Choisissez un point de vue sur cette partie fictive.</p>
    {(Object.keys(etapes) as Etape[]).map(e =>
      <button key={e} disabled={occupe} onClick={() => ouvrir(e)}>{etapes[e]}</button>)}
    <div aria-live="polite">{occupe && <p>Chargement…</p>}
      {erreur && <p role="alert">{erreur}</p>}
      {vue && <><h3>{etapes[vue.etape]}</h3><Resultat analyse={vue.analyse}/></>}
    </div></section>;
}
