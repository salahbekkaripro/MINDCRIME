import { useState } from 'react';
import { createRoot } from 'react-dom/client';
import { InvestigationD5 } from './InvestigationD5';
import { Deductions } from './Deductions';
import { InterrogatoireExemple } from './InterrogatoireExemple';
import './styles.css';
import './modules.css';

function Page() {
  const initial = new URLSearchParams(location.search).get('partie') ?? 'exemple';
  const [id, setId] = useState(initial);
  const [selection, setSelection] = useState(initial);
  return <>
    <nav className="module-nav" aria-label="Parcours autonomes">
      <span>MINDCRIME</span>
      <a href="/">Enquête commune</a>
      <a href="/temoignages.html">Témoignages · D2</a>
      <a href="/generation.html">Génération · D1</a>
      <a href="/chronologies.html">Déplacements · D3</a>
      <a href="/generation.html#interrogatoire">Interrogatoire · D4</a>
      <a href="/alibi.html">Alibi · D4-B</a>
      <a href="/deductions.html" aria-current="page">Hypothèses · D5</a>
    </nav>
    <main className="container">
      <header><h1>MINDCRIME · Hypothèses et déductions</h1>
        <p>Le moteur conserve les scénarios possibles et explique les éliminations certaines.</p></header>
      <p>Les exemples ci-dessous sont des scénarios fictifs autonomes. Ils ne correspondent pas aux parties des autres parcours.</p>
      <InvestigationD5/>
      <section className="panel">
        <form onSubmit={e => { e.preventDefault(); setSelection(id.trim()); }}>
          <label>Partie de démonstration <select value={id} onChange={e => setId(e.target.value)}>
            <option value="exemple">Indices disponibles</option>
            <option value="sans-horaire">Horaire inconnu</option>
            <option value="sans-d3">Vérificateur temporel indisponible</option>
          </select></label>{' '}<button>Ouvrir</button>
        </form>
        <Deductions partieId={selection}/>
      </section>
      <section className="panel"><InterrogatoireExemple/></section>
    </main>
  </>;
}
createRoot(document.getElementById('root')!).render(<Page/>);
