import { useCallback, useEffect, useState } from "react";
import { accuser, appeler, chapitreSuivant, creer, etat, rejoindre } from "./api";
import { EtatCoop, Role } from "./types";

const CLE = "mindcrime-coop-jeton";

const ROLES: Record<Role, { titre: string; mission: string }> = {
  HOLMES: { titre: "Holmes, le chronométreur", mission: "Vous ne voyez que les emplois du temps déclarés." },
  WATSON: { titre: "Watson, le confident", mission: "Vous ne voyez que les témoignages recueillis." }
};

const VERDICTS: Record<string, string> = {
  ALIBI_SOLIDE: "Alibi solide",
  COUPABLE_POSSIBLE: "Coupable possible",
  NON_VERIFIABLE: "Non vérifiable",
  ECARTE_PAR_TEMOIGNAGE: "Écarté par témoignage",
  TEMOIGNAGES_CONTRADICTOIRES: "Témoignages contradictoires",
  NON_ECARTE: "Non écarté"
};

/**
 * F3 : enquête à deux. L'écran affiche la vue d'un joueur (pièces de son rôle, analyse calculée par le
 * serveur, coups de fil) et se rafraîchit toutes les 3 secondes pour suivre les actions du partenaire.
 * Un jeton par onglet (sessionStorage) permet de jouer les deux rôles dans deux onglets.
 */
export function CoopApp() {
  const [jeton, setJeton] = useState<string | null>(() => sessionStorage.getItem(CLE));
  const [vue, setVue] = useState<EtatCoop | null>(null);
  const [nom, setNom] = useState("");
  const [code, setCode] = useState(() => new URLSearchParams(location.search).get("code") ?? "");
  const [accuse, setAccuse] = useState("");
  const [erreur, setErreur] = useState<string | null>(null);

  const rafraichir = useCallback(async () => {
    if (!jeton) return;
    try {
      setVue(await etat(jeton));
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    }
  }, [jeton]);

  useEffect(() => {
    rafraichir();
    const minuterie = setInterval(rafraichir, 3000);
    return () => clearInterval(minuterie);
  }, [rafraichir]);

  async function executer(operation: () => Promise<EtatCoop>) {
    setErreur(null);
    try {
      setVue(await operation());
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    }
  }

  async function inscrire(operation: () => Promise<{ jeton: string }>) {
    setErreur(null);
    try {
      const i = await operation();
      sessionStorage.setItem(CLE, i.jeton);
      setJeton(i.jeton);
    } catch (e) {
      setErreur(e instanceof Error ? e.message : "Erreur inconnue");
    }
  }

  function quitter() {
    sessionStorage.removeItem(CLE);
    setJeton(null);
    setVue(null);
  }

  if (!jeton || !vue) {
    return (
      <div className="container">
        <header>
          <h1>MINDCRIME — Enquête à deux</h1>
          <p>Holmes examine les emplois du temps, Watson recueille les témoignages. Seuls, aucun des deux ne peut conclure.</p>
        </header>
        {erreur && <div className="error">{erreur}</div>}
        <section className="panel">
          <div className="formulaire-deplacement">
            <label>
              Votre nom
              <input value={nom} maxLength={64} onChange={(e) => setNom(e.target.value)} />
            </label>
            <button type="button" onClick={() => inscrire(() => creer(nom))}>
              Créer une enquête (Holmes)
            </button>
          </div>
          <div className="formulaire-deplacement">
            <label>
              Code reçu de votre partenaire
              <input value={code} maxLength={16} onChange={(e) => setCode(e.target.value.toUpperCase())} />
            </label>
            <button type="button" className="secondary" disabled={!code} onClick={() => inscrire(() => rejoindre(code, nom))}>
              Rejoindre (Watson)
            </button>
          </div>
        </section>
      </div>
    );
  }

  const enCours = vue.statut === "EN_COURS";
  const nomDe = (c: string | null) => vue.suspects.find((s) => s.code === c)?.nom ?? "—";
  const lien = `${location.origin}${location.pathname}?code=${vue.code}`;

  return (
    <div className="container">
      <header>
        <h1>{ROLES[vue.role].titre}</h1>
        <p>
          {vue.joueur} · {ROLES[vue.role].mission} · Partenaire : {vue.partenaire ?? "en attente…"}{" "}
          <button type="button" className="secondary" onClick={quitter}>
            Quitter
          </button>
        </p>
      </header>

      {erreur && <div className="error">{erreur}</div>}

      {vue.statut === "EN_ATTENTE" && (
        <section className="panel">
          <h2>Invitez votre partenaire</h2>
          <p>
            Code de la partie : <strong>{vue.code}</strong> — ou envoyez ce lien : <code>{lien}</code>
          </p>
        </section>
      )}

      {vue.resultat && (
        <section className="panel">
          <h2>
            <span className={`statut statut-${vue.statut === "RESOLUE" ? "COMPATIBLE" : "INCOMPATIBLE"}`}>
              {vue.statut === "RESOLUE" ? "Affaire résolue" : "Échec"}
            </span>
          </h2>
          <p>{vue.resultat}</p>
        </section>
      )}

      <section className="panel">
        <h2>{vue.affaire.nom}</h2>
        <p>{vue.affaire.description}</p>
        <p className="note">
          Scène du crime : {vue.affaire.sceneLieuNom} à {vue.affaire.sceneHeure} · Chapitre {vue.chapitre}/{vue.chapitres} ·
          Coups de fil restants : {vue.appelsRestants}
        </p>
        <button type="button" disabled={!enCours || vue.chapitre >= vue.chapitres} onClick={() => executer(() => chapitreSuivant(jeton, vue.chapitre))}>
          Chapitre suivant
        </button>
      </section>

      <section className="panel">
        <h2>Mes pièces</h2>
        {vue.role === "HOLMES" ? (
          <table className="liaisons">
            <thead>
              <tr>
                <th>Suspect</th>
                <th>Emploi du temps déclaré</th>
              </tr>
            </thead>
            <tbody>
              {vue.emploisDuTemps.map((e) => (
                <tr key={e.suspect}>
                  <td>{e.nom}</td>
                  <td>
                    {e.etapes.length === 0
                      ? "aucun horaire pour l'instant"
                      : e.etapes
                          .map(
                            (x) =>
                              `${x.lieuNom} ${x.arriveeAuPlusTot === x.arriveeAuPlusTard ? `à ${x.arriveeAuPlusTot}` : `entre ${x.arriveeAuPlusTot} et ${x.arriveeAuPlusTard}`}${x.dureeSurPlaceMinutes ? ` (${x.dureeSurPlaceMinutes} min)` : ""}`
                          )
                          .join(" → ")}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        ) : (
          <ul>
            {vue.temoignages.map((t, i) => (
              <li key={i}>
                <strong>{t.temoin}</strong> : « {t.nom} était {t.nature === "PRESENCE" ? "à" : "absent(e) de"} {t.lieuNom} à {t.heure} »
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="panel">
        <h2>Mon analyse</h2>
        <table className="liaisons">
          <tbody>
            {vue.analyse.map((c) => (
              <tr key={c.suspect}>
                <td>{c.nom}</td>
                <td>
                  <span className={`statut statut-${c.ecarte ? "COMPATIBLE" : c.verdict === "COUPABLE_POSSIBLE" ? "INCOMPATIBLE" : "NON_VERIFIABLE"}`}>
                    {VERDICTS[c.verdict] ?? c.verdict}
                  </span>
                </td>
                <td className="note">{c.motif}</td>
                <td>
                  <button type="button" className="secondary" disabled={!enCours || vue.appelsRestants === 0} onClick={() => executer(() => appeler(jeton, c.suspect, vue.chapitre, vue.appelsRestants))}>
                    Appeler mon partenaire
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <section className="panel">
        <h2>Coups de fil</h2>
        {vue.appels.length === 0 ? (
          <p className="note">Aucun appel pour l'instant.</p>
        ) : (
          <ul>
            {vue.appels.map((a, i) => (
              <li key={i}>
                Chapitre {a.chapitre} — <strong>{a.de === vue.role ? "Vous" : a.de === "HOLMES" ? "Holmes" : "Watson"}</strong> :{" "}
                {a.nom} → {VERDICTS[a.verdict] ?? a.verdict}. <span className="note">{a.motif}</span>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="panel">
        <h2>Accusation commune</h2>
        <p className="note">
          Ma proposition : {nomDe(vue.maProposition)} · Proposition de mon partenaire : {nomDe(vue.propositionPartenaire)}
        </p>
        <div className="formulaire-deplacement">
          <label>
            Suspect
            <select value={accuse} onChange={(e) => setAccuse(e.target.value)}>
              <option value="">— choisir —</option>
              {vue.suspects.map((s) => (
                <option key={s.code} value={s.code}>
                  {s.nom}
                </option>
              ))}
            </select>
          </label>
          <button type="button" disabled={!enCours || !accuse} onClick={() => executer(() => accuser(jeton, accuse))}>
            Proposer
          </button>
        </div>
      </section>
    </div>
  );
}
