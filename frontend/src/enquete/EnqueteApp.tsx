import { useState } from 'react';
import { Resultat } from '../Deductions';
import { ClientEnquete, type Etat, type Reference } from './ClientEnquete';

const onglets = ['Enquête', 'Interrogatoires', 'Témoignages', 'Déplacements', 'Déductions'] as const;
type Onglet = typeof onglets[number];
export function EnqueteApp() {
  const [api, setApi] = useState<ClientEnquete>();
  const [etat, setEtat] = useState<Etat>();
  const [nom, setNom] = useState('demo');
  const [mot, setMot] = useState('mindcrime-demo');
  const [occupe, setOccupe] = useState(false);
  const [erreur, setErreur] = useState('');
  const [onglet, setOnglet] = useState<Onglet>('Enquête');
  const [seed, setSeed] = useState('42');
  const [nombre, setNombre] = useState(5);
  const [suspect, setSuspect] = useState('S1');
  const [instant, setInstant] = useState(1200);
  const [lieu, setLieu] = useState('L1');
  const [nature, setNature] = useState('PRESENCE');
  const [horodatage, setHorodatage] = useState('');
  const [arrivee, setArrivee] = useState('L2');
  const [departHeure, setDepartHeure] = useState('20:00');
  const [arriveeHeure, setArriveeHeure] = useState('21:00');
  const nomId = (refs: Reference[], id: string) => refs.find(r => r.id === id || r.reference === id)?.nom ?? id;
  function installer(e: Etat) {
    if (etat?.partieId !== e.partieId) setHorodatage(`${e.jour}T20:00:00`);
    setEtat(e);
    history.replaceState(null, '', `/?partie=${encodeURIComponent(e.partieId)}`);
  }
  async function effectuer(operation: () => Promise<Etat>) {
    setOccupe(true); setErreur('');
    try { installer(await operation()); }
    catch (e) { setErreur(e instanceof Error ? e.message : 'Le service est indisponible.'); }
    finally { setOccupe(false); }
  }
  async function ouvrir() {
    setOccupe(true); setErreur('');
    try {
      const client = new ClientEnquete('Basic ' + btoa(`${nom}:${mot}`));
      await client.session(); setApi(client);
      const id = new URLSearchParams(location.search).get('partie');
      if (id) installer(await client.etat(id));
    } catch (e) { setErreur(e instanceof Error ? e.message : 'Connexion impossible.'); }
    finally { setOccupe(false); }
  }
  const choixSuspect = <label>Suspect<select value={suspect} onChange={e => setSuspect(e.target.value)}>
    {etat?.suspects.map(s => <option key={s.id} value={s.id}>{s.nom}</option>)}</select></label>;
  const choixLieu = <label>Lieu<select value={lieu} onChange={e => setLieu(e.target.value)}>
    {etat?.lieux.map(l => <option key={l.id} value={l.id}>{l.nom}</option>)}</select></label>;
  return <>
    <header className="jeu-header"><a href="/" className="jeu-marque">MINDCRIME</a>
      <span>Une enquête, tous les faits.</span>
      {api && <button onClick={() => { setApi(undefined); setEtat(undefined); setMot(''); }}>Fermer la session</button>}
    </header>
    <main className="container jeu">
      {!api ? <section className="panel connexion"><h1>Ouvrir le dossier</h1>
        <p>Générez une enquête, interrogez ses suspects et confrontez leurs déclarations aux indices.</p>
        <form onSubmit={e => { e.preventDefault(); void ouvrir(); }}>
          <label>Identifiant<input autoComplete="username" required value={nom} onChange={e => setNom(e.target.value)}/></label>
          <label>Mot de passe<input type="password" autoComplete="current-password" required value={mot} onChange={e => setMot(e.target.value)}/></label>
          <p className="note">Compte local de démonstration : demo / mindcrime-demo</p>
          <button disabled={occupe}>{occupe ? 'Ouverture…' : 'Ouvrir une session'}</button>
        </form></section> : <>
        <section className="panel"><h1>{etat ? 'Votre enquête' : 'Commencer une enquête'}</h1>
          <form className="jeu-form" onSubmit={e => { e.preventDefault(); if (api) void effectuer(() => api.creer(Number(seed), nombre)); }}>
            <label>Graine<input type="number" required step="1" value={seed} onChange={e => setSeed(e.target.value)}/></label>
            <label>Suspects<select value={nombre} onChange={e => setNombre(Number(e.target.value))}>
              {[3,4,5,6].map(n => <option key={n} value={n}>{n} suspects</option>)}</select></label>
            <button disabled={occupe}>{occupe ? 'Chargement…' : 'Nouvelle enquête'}</button>
            {etat && <button type="button" className="secondary" disabled={occupe} onClick={() => void effectuer(() => api.etat(etat.partieId))}>Actualiser le dossier</button>}
          </form>
          {etat && <p className="note">Dossier {etat.partieId} · {etat.jour} · Horaires en UTC. Le lien de cette page permet de reprendre le dossier après connexion.</p>}
        </section>
        {etat && <>
          <nav className="jeu-tabs" aria-label="Étapes de l’enquête">{onglets.map(o =>
            <button key={o} className={onglet === o ? 'actif' : 'secondary'} onClick={() => setOnglet(o)}>{o}</button>)}</nav>
          <section className="panel" aria-live="polite">
            {onglet === 'Enquête' && <><h2>Le crime</h2><p>Le crime a eu lieu dans {etat.enquete.crime.lieuNom}, à {etat.enquete.crime.creneauLibelle}.</p>
              <div className="grid">{etat.enquete.suspects.map(s => <article className="card" key={s.id}><h3>{s.nom}</h3><p>{s.profil}</p></article>)}</div>
              <h2>Indices accessibles</h2><ul className="jeu-liste">{etat.enquete.indicesVisibles.map(i => <li key={i.id}><strong>{i.id}</strong> · {i.description}</li>)}</ul>
              <p>Les mêmes suspects, lieux et indices sont utilisés dans les quatre autres étapes.</p></>}
            {onglet === 'Interrogatoires' && <><h2>Interroger un suspect</h2><form className="jeu-form" onSubmit={e => { e.preventDefault(); void effectuer(() => api.interroger(etat.partieId, suspect, instant)); }}>
              {choixSuspect}<label>À quelle heure ?<select value={instant} onChange={e => setInstant(Number(e.target.value))}>{etat.horaires.map(h => <option key={h.minutes} value={h.minutes}>{h.libelle}</option>)}</select></label>
              <button disabled={occupe}>Poser la question</button></form>
              <p className="note">Chaque réponse précise est enregistrée dans les témoignages. Les indices déjà accessibles sont pris en compte.</p>
              <ul className="jeu-liste">{etat.reponses.map((r,i) => <li key={i}><strong>{nomId(etat.suspects, r.suspectId)}</strong> — {r.texte}</li>)}</ul></>}
            {onglet === 'Témoignages' && <><h2>Consigner une déclaration</h2>
              <form className="jeu-form" onSubmit={e => { e.preventDefault(); void effectuer(async () => {
                await api.declarer(etat.partieId, etat.suspects.find(s => s.id === suspect)!.reference,
                  etat.lieux.find(l => l.id === lieu)!.reference, new Date(horodatage + 'Z').toISOString(), nature);
                return api.etat(etat.partieId);
              }); }}>{choixSuspect}{choixLieu}
                <label>Déclaration<select value={nature} onChange={e => setNature(e.target.value)}><option value="PRESENCE">Présence</option><option value="ABSENCE">Absence</option></select></label>
                <label>Date et heure UTC<input type="datetime-local" step="1" required value={horodatage} onChange={e => setHorodatage(e.target.value)}/></label>
                <button disabled={occupe}>Enregistrer la déclaration</button></form>
              <h3>{etat.contradictions.conflits.length} incompatibilité(s) entre témoignages</h3>
              {etat.contradictions.conflits.map((c,i) => <p className="jeu-conflit" key={i}>{c.message}</p>)}
              <ul className="jeu-liste">{etat.temoignages.map(t => <li key={t.id}>
                {nomId(etat.suspects, t.suspectConcerneId)} · {t.nature === 'PRESENCE' ? 'Présence' : 'Absence'} · {nomId(etat.lieux,t.lieuId)} · {t.instant}<br/><small>Référence : {t.id}</small>
              </li>)}</ul><p className="note">Une incompatibilité ne désigne pas automatiquement un menteur ou un coupable.</p></>}
            {onglet === 'Déplacements' && <><h2>Vérifier un déplacement</h2><p className="note">Une liaison du plan prend une heure, soit un créneau de l’enquête.</p>
              <form className="jeu-form" onSubmit={e => { e.preventDefault(); void effectuer(async () => {
                await api.deplacement(etat.partieId,suspect,lieu,departHeure,arrivee,arriveeHeure); return api.etat(etat.partieId);
              }); }}>{choixSuspect}{choixLieu}<label>Départ<input type="time" required value={departHeure} onChange={e => setDepartHeure(e.target.value)}/></label>
                <label>Arrivée au lieu<select value={arrivee} onChange={e => setArrivee(e.target.value)}>{etat.lieux.map(l => <option key={l.id} value={l.id}>{l.nom}</option>)}</select></label>
                <label>Heure d’arrivée<input type="time" required value={arriveeHeure} onChange={e => setArriveeHeure(e.target.value)}/></label>
                <button disabled={occupe}>Vérifier le trajet</button></form>
              <ul className="jeu-liste">{etat.deplacements.map(d => <li key={d.id}><strong>{nomId(etat.suspects,d.suspect)} · {d.statut}</strong><p>{d.motif}</p></li>)}</ul>
              <details><summary>Voir les liaisons du plan</summary><ul>{etat.reseau.liaisons.map((l,i) => <li key={i}>{nomId(etat.lieux,l.lieuA)} ↔ {nomId(etat.lieux,l.lieuB)} : {l.dureeMinutes} min</li>)}</ul></details></>}
            {onglet === 'Déductions' && <><h2>Les hypothèses de cette enquête</h2><p>Les conclusions sont conditionnelles aux indices accessibles et aux témoignages retenus. Une contradiction ou une information manquante conserve l’incertitude.</p>
              <button disabled={occupe} onClick={() => void effectuer(async () => { await api.analyser(etat.partieId); return api.etat(etat.partieId); })}>Analyser le dossier</button>
              {etat.deduction ? <Resultat analyse={etat.deduction} noms={Object.fromEntries(etat.suspects.map(s => [s.id, s.nom]))}/> : <p>Aucune analyse actuelle. Une nouvelle déclaration nécessite de recalculer les hypothèses.</p>}</>}
          </section>
        </>}
      </>}
      {erreur && <p className="error" role="alert">{erreur}</p>}
      <details className="jeu-ateliers"><summary>Parcours autonomes</summary><nav>
        <a href="/generation.html">Génération</a><a href="/temoignages.html">Témoignages</a><a href="/chronologies.html">Chronologies</a><a href="/generation.html#interrogatoire">Interrogatoire d’exemple</a><a href="/deductions.html">Déduction d’exemple</a>
      </nav></details>
    </main>
  </>;
}
