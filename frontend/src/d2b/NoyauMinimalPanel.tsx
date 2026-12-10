import type { NoyauMinimal } from './types';
import './d2b.css';

type Props = {
  resultat?: NoyauMinimal; chargement: boolean; desactive: boolean; ancien: boolean;
  lectureValide: boolean; erreur: string; expliquer: () => void;
  nomSuspect: (id: string) => string; nomLieu: (id: string) => string;
};

/** Présentation du résultat Java uniquement ; aucun contrôle de cohérence n'est réalisé ici. */
export function NoyauMinimalPanel({ resultat, chargement, desactive, ancien, lectureValide, erreur,
  expliquer, nomSuspect, nomLieu }: Props) {
  const obtenu = resultat?.statut === 'NOYAU_TROUVE';
  const titre = !resultat ? 'Demander une explication' : {
    NOYAU_TROUVE: 'Noyau minimal obtenu', AUCUN_NOYAU: 'Aucun noyau incompatible détecté',
    NON_VERIFIABLE: 'Informations insuffisantes', INTERROMPUE: 'Calcul incomplet',
  }[resultat.statut];

  return <section className="card analysis d2b-panel" aria-labelledby="d2b-title" aria-busy={chargement}>
    <div className="analysis-heading"><div><span className="eyebrow dark">EXPLICATION · D2-B</span>
      <h3 id="d2b-title">Comprendre la contradiction</h3></div></div>
    <p>Identifiez un groupe de déclarations qui ne peuvent pas être vraies ensemble, sans déclaration superflue dans ce groupe.</p>
    <button className="primary d2b-explain" disabled={desactive || !lectureValide} onClick={expliquer}>
      {chargement ? 'Calcul en cours…' : 'Expliquer la contradiction'}
    </button>
    {chargement && <p role="status">Calcul en cours sur le serveur…</p>}
    {erreur && <p role="alert" className="error">{erreur}</p>}
    {ancien && <div role="status" className="d2b-warning"><strong>Résultat ancien</strong>
      <p>Les déclarations enregistrées ont changé. Le résultat ci-dessous concerne leur ancienne révision. Demandez une nouvelle explication.</p></div>}
    {!lectureValide && <p className="d2b-warning" role="status">L’état du dossier doit être vérifié. Utilisez « Actualiser » avant une nouvelle analyse.</p>}
    {!chargement && <div className={`d2b-result ${ancien ? 'd2b-old' : ''}`}>
      <h4>{erreur && resultat ? 'Dernier résultat conservé — nouvelle demande en erreur' : titre}</h4>
      {!resultat ? <p>Enregistrez vos témoignages, puis lancez l’explication. Elle inclut les présences, les absences et les présences parmi plusieurs lieux.</p> : <>
        {resultat.completude === 'INCOMPLETE' && <p className="d2b-warning">Données incomplètes : certaines déclarations accessibles ne sont pas exploitables. Le contrôle porte uniquement sur les autres.</p>}
        {resultat.statut === 'INTERROMPUE' && <p className="d2b-warning">{resultat.causeInterruption === 'ANNULATION'
          ? 'Le calcul a été interrompu.' : 'La limite de calcul du serveur a été atteinte.'} Aucun noyau minimal n’est garanti.</p>}
        <p>{resultat.message}</p>
        {obtenu && <>
          <p className="d2b-guarantee">{ancien ? 'Garantie pour l’ancienne révision' : erreur ? 'Garantie du résultat précédent' : !lectureValide ? 'Garantie sur la révision analysée, à actualiser' : 'Minimalité garantie par Java'} · par inclusion</p>
          <p className="d2b-motif">Motif : {resultat.motif === 'CONTRAINTES_DE_PRESENCE_INCOMPATIBLES'
            ? 'Contraintes de présence incompatibles' : resultat.motif}</p>
          <h4>Noyau · {resultat.declarationsNoyau.length} déclarations</h4>
          <ol className="d2b-core">{resultat.declarationsNoyau.map(d => <li key={d.id}>
            <strong>{nomSuspect(d.suspectConcerneId)}</strong>
            <p>{d.nature === 'PRESENCE_PARMI' ? 'Présent dans l’un des lieux : '
              : d.nature === 'PRESENCE' ? 'Présent : ' : 'Absent : '}{d.lieuIds.map(nomLieu).join(' ou ')}</p>
            <p>{new Date(d.instant).toLocaleString('fr-FR', { timeZone: 'UTC' })} UTC · Témoignage de {nomSuspect(d.auteurId)}</p>
            <a href={`#declaration-${d.id}`}>Référence : {d.id}</a>
          </li>)}</ol>
          <p>Retirer n’importe laquelle de ces déclarations rend <strong>ce groupe</strong> cohérent. D’autres conflits peuvent subsister dans le dossier. Ce n’est ni une garantie de taille minimum, ni une recherche de tous les noyaux.</p>
        </>}
        <details className="d2b-context"><summary>Contexte de l’analyse</summary><dl>
          <dt>Partie</dt><dd>{resultat.partieId}</dd><dt>Révision analysée</dt><dd>{resultat.revision}</dd>
          <dt>Périmètre</dt><dd>{resultat.perimetre}</dd><dt>Règles</dt><dd>{resultat.profilRegles}</dd>
          <dt>Appels du vérificateur Java</dt><dd>{resultat.nombreAppels}</dd>
        </dl></details>
      </>}
    </div>}
    <p className="form-note">Seules les déclarations accessibles sont prises en compte. Les déplacements et la culpabilité ne sont pas évalués ici. Actualisez pour vérifier un changement effectué ailleurs.</p>
  </section>;
}
