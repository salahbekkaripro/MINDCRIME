import React from 'react';
import { createRoot } from 'react-dom/client';
import { TemoignagesApp } from './TemoignagesApp';
import './style.css';
import './modules.css';

function App() {
  return <>
    <nav className="module-nav" aria-label="Parcours autonomes">
      <span>MINDCRIME</span>
      <a href="/">Enquête commune</a>
      <a href="/temoignages.html" aria-current="page">Témoignages · D2</a>
      <a href="/generation.html">Génération · D1</a>
      <a href="/chronologies.html">Déplacements · D3</a>
      <a href="/generation.html#interrogatoire">Interrogatoire · D4</a>
      <a href="/alibi.html">Alibi · D4-B</a>
      <a href="/deductions.html">Hypothèses · D5</a>
    </nav>
    <TemoignagesApp />
  </>;
}

createRoot(document.getElementById('root')!).render(<React.StrictMode><App /></React.StrictMode>);
