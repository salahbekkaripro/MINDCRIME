import React from 'react';
import { createRoot } from 'react-dom/client';
import { Alibi } from './components/Alibi';
import './styles.css';
import './modules.css';

// D4-B : parcours autonome du mode Alibi.
createRoot(document.getElementById('root')!).render(<React.StrictMode>
  <nav className="module-nav" aria-label="Parcours autonomes">
    <span>MINDCRIME</span>
    <a href="/">Enquête commune</a>
    <a href="/temoignages.html">Témoignages · D2</a>
    <a href="/generation.html">Génération · D1</a>
    <a href="/chronologies.html">Déplacements · D3</a>
    <a href="/generation.html#interrogatoire">Interrogatoire · D4</a>
    <a href="/alibi.html" aria-current="page">Alibi · D4-B</a>
    <a href="/deductions.html">Hypothèses · D5</a>
  </nav>
  <Alibi />
</React.StrictMode>);
