import React from 'react';
import { createRoot } from 'react-dom/client';
import { App } from './App';
import { Interrogatoire } from './components/Interrogatoire';
import './styles.css';
import './modules.css';

// Point d'entrée commun : les composants, le client et le CSS D1 restent inchangés.
createRoot(document.getElementById('root')!).render(<React.StrictMode>
  <nav className="module-nav" aria-label="Parcours autonomes">
    <span>MINDCRIME</span>
      <a href="/">Enquête commune</a>
    <a href="/temoignages.html">Témoignages · D2</a>
    <a href="/generation.html" aria-current="page">Génération · D1</a>
    <a href="/chronologies.html">Déplacements · D3</a>
    <a href="/generation.html#interrogatoire">Interrogatoire · D4</a>
    <a href="/alibi.html">Alibi · D4-B</a>
    <a href="/deductions.html">Hypothèses · D5</a>
  </nav>
  <App />
  <section id="interrogatoire"><Interrogatoire /></section>
</React.StrictMode>);
