import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { DeplacementsApp } from "./DeplacementsApp";
import "../styles.css";
import "./chronologies.css";
import "../modules.css";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <nav className="module-nav" aria-label="Parcours autonomes">
      <span>MINDCRIME</span>
      <a href="/">Enquête commune</a>
      <a href="/temoignages.html">Témoignages · D2</a>
      <a href="/generation.html">Génération · D1</a>
      <a href="/chronologies.html" aria-current="page">Déplacements · D3</a>
      <a href="/generation.html#interrogatoire">Interrogatoire · D4</a>
      <a href="/alibi.html">Alibi · D4-B</a>
      <a href="/deductions.html">Hypothèses · D5</a>
    </nav>
    <DeplacementsApp />
  </StrictMode>
);
