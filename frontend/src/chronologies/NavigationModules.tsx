/** Navigation entre les parcours autonomes, partagée par les deux pages D3. */
export function NavigationModules({ courant }: { courant: "deplacements" | "emplois" }) {
  return (
    <nav className="module-nav" aria-label="Parcours autonomes">
      <span>MINDCRIME</span>
      <a href="/">Enquête commune</a>
      <a href="/temoignages.html">Témoignages · D2</a>
      <a href="/generation.html">Génération · D1</a>
      <a href="/chronologies.html" aria-current={courant === "deplacements" ? "page" : undefined}>
        Déplacements · D3
      </a>
      <a href="/emplois-du-temps.html" aria-current={courant === "emplois" ? "page" : undefined}>
        Emplois du temps · D3-B
      </a>
      <a href="/generation.html#interrogatoire">Interrogatoire · D4</a>
      <a href="/alibi.html">Alibi · D4-B</a>
      <a href="/deductions.html">Hypothèses · D5</a>
    </nav>
  );
}
