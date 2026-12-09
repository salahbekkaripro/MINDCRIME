import { useState } from 'react';
type Etat = { id: string; revision: number; candidats: string[]; observations: Record<string,string>; indices: {id:string;titre:string;examine:boolean}[]; eliminations:{candidat:string;indiceId:string;observation:string;explication:string}[]; scenario:string; methode:string };
type Classement = { statut:string; recommande:string|null; methode:string; explication:string; scores:{indiceId:string;titre:string;gainBits:number|null;groupes:Record<string,number>;statut:string}[] };
export function InvestigationD5() {
  const [nom,setNom]=useState('demo'); const [mot,setMot]=useState('');
  const [connexion,setConnexion]=useState<{auth:string;csrf:string}|null>(null);
  const [etat,setEtat]=useState<Etat|null>(null); const [classement,setClassement]=useState<Classement|null>(null);
  const [erreur,setErreur]=useState(''); const [occupe,setOccupe]=useState(false);
  const [id,setId]=useState(new URLSearchParams(location.search).get('investigation')??'');
  async function requete<T>(url:string,method='GET',session=connexion):Promise<T|null> {
    if (!session) throw new Error('Ouvrez une session.');
    const r=await fetch(url,{method,cache:'no-store',credentials:'same-origin',headers:{Authorization:session.auth,...(method==='POST'?{'X-XSRF-TOKEN':session.csrf}:{})}});
    if (r.status===204) return null;
    const data=await r.json();
    if (!r.ok) throw new Error(data.detail??data.title??'Requête impossible.');
    return data as T;
  }
  async function action(f:()=>Promise<void>) { setOccupe(true);setErreur('');try {await f();} catch(e){setErreur(e instanceof Error?e.message:'Erreur réseau.');}finally{setOccupe(false);} }
  function afficher(e:Etat) {setEtat(e);setId(e.id);const u=new URL(location.href);u.searchParams.set('investigation',e.id);history.replaceState(null,'',u);}
  async function ouvrir() {
    const e=await requete<Etat>('/api/v1/d5/investigations/'+encodeURIComponent(id));
    if(e){afficher(e);setClassement(await requete<Classement>('/api/v1/d5/investigations/'+e.id+'/recommandations'));}
  }
  return <section className="panel" aria-labelledby="investigation-d5">
    <h2 id="investigation-d5">R3 · Quel indice examiner ?</h2>
    <p>Enquête fictive autonome : les traces sont supposées fiables. Le classement utilise des suspects équiprobables et des examens de même coût ; il ne connaît pas la réponse cachée.</p>
    {!connexion?<form onSubmit={e=>{e.preventDefault();void action(async()=>{
      const auth='Basic '+btoa(nom+':'+mot); const r=await fetch('/api/v1/session',{headers:{Authorization:auth},cache:'no-store'});
      if(!r.ok)throw new Error('Connexion impossible.'); const s=await r.json();setConnexion({auth,csrf:s.csrfToken});setMot('');
    });}}>
      <label>Compte <input value={nom} onChange={e=>setNom(e.target.value)} autoComplete="username"/></label>
      <label>Mot de passe <input type="password" value={mot} onChange={e=>setMot(e.target.value)} autoComplete="current-password"/></label>
      <button disabled={occupe}>Ouvrir une session</button>
    </form>:<>
      <button disabled={occupe} onClick={()=>void action(async()=>{const e=await requete<Etat>('/api/v1/d5/investigations','POST');if(e){afficher(e);setClassement(null);}})}>Nouvelle investigation</button>
      <form onSubmit={e=>{e.preventDefault();void action(ouvrir);}}><label>Investigation à reprendre <input value={id} onChange={e=>setId(e.target.value)}/></label><button disabled={occupe||!id.trim()}>Reprendre</button></form>
    </>}
    {occupe&&<p role="status">Action en cours…</p>}
    {erreur&&<p role="alert">{erreur}</p>}
    <div aria-live="polite">{etat&&<>
      <p>Investigation {etat.id} · révision {etat.revision}</p>
      <h3>Candidats compatibles avec les indices examinés</h3><p>{etat.candidats.join(', ')||'Aucun candidat : contexte incohérent.'}</p>
      {etat.eliminations.length>0&&<><h3>Pourquoi ces candidats sont-ils écartés ?</h3>
        <ul>{etat.eliminations.map(e=><li key={e.candidat+':'+e.indiceId}>{e.explication}</li>)}</ul></>}
      {etat.candidats.length===1&&<p>Un seul candidat reste compatible dans ce scénario de démonstration.</p>}
      <button disabled={occupe} onClick={()=>void action(async()=>setClassement(await requete<Classement>('/api/v1/d5/investigations/'+etat.id+'/recommandations','POST')))}>Quel indice examiner ?</button>
      {classement&&<><h3>{classement.recommande?'Indice recommandé : '+classement.recommande:'Aucune investigation supplémentaire recommandée'}</h3>
        <p>{classement.explication}</p>
        <p>Le gain attendu mesure la diminution moyenne d’incertitude, pas une probabilité de culpabilité.</p>
        <table><thead><tr><th>Indice</th><th>Gain attendu</th><th>Groupes possibles</th></tr></thead><tbody>{classement.scores.map(s=><tr key={s.indiceId}><td>{s.titre}</td><td>{s.gainBits===null?'Non estimable':s.gainBits.toFixed(3)+' bits'}</td><td>{Object.entries(s.groupes).map(([k,v])=>k+' : '+v).join(' / ')}</td></tr>)}</tbody></table></>}
      <h3>Examiner un indice</h3><ul>{etat.indices.map(i=><li key={i.id}>{i.titre}{' '}{i.examine?<strong>Résultat : {etat.observations[i.id]}</strong>:<button disabled={occupe} onClick={()=>void action(async()=>{
        const e=await requete<Etat>('/api/v1/d5/investigations/'+etat.id+'/indices/'+i.id+'/examens','POST');if(e){afficher(e);setClassement(null);}
      })}>Examiner {i.id}</button>}</li>)}</ul>
      <p>Après un examen, le classement précédent devient périmé. Recalculez-le pour les candidats restants.</p>
    </>}</div>
  </section>;
}
