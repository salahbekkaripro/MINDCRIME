import { EtatCoop, Inscription } from "./types";

const API_BASE = import.meta.env.VITE_API_URL ?? "";
const BASE = `${API_BASE}/api/v1/coop/parties`;
const JETON = "X-Joueur-Coop";

async function lire<T>(reponse: Response): Promise<T> {
  if (!reponse.ok) {
    let message = `Erreur HTTP ${reponse.status}`;
    try {
      const p = (await reponse.json()) as { title?: string; detail?: string };
      if (p.title || p.detail) message = `${p.title ?? "Erreur"} : ${p.detail ?? ""}`;
    } catch {
      // corps non JSON
    }
    throw new Error(message);
  }
  return (await reponse.json()) as T;
}

const json = { "Content-Type": "application/json" };

export async function creer(nom: string): Promise<Inscription> {
  return lire(await fetch(BASE, { method: "POST", headers: json, body: JSON.stringify({ nom }) }));
}

export async function rejoindre(code: string, nom: string): Promise<Inscription> {
  return lire(
    await fetch(`${BASE}/${encodeURIComponent(code.trim())}/joueurs`, {
      method: "POST",
      headers: json,
      body: JSON.stringify({ nom })
    })
  );
}

export async function etat(jeton: string): Promise<EtatCoop> {
  return lire(await fetch(`${BASE}/moi`, { headers: { [JETON]: jeton } }));
}

async function action(jeton: string, chemin: string, suspect?: string, contexte: Record<string, string> = {}): Promise<EtatCoop> {
  return lire(
    await fetch(`${BASE}/moi/${chemin}`, {
      method: "POST",
      headers: { ...(suspect ? json : {}), ...contexte, [JETON]: jeton },
      body: suspect ? JSON.stringify({ suspect }) : undefined
    })
  );
}

export const chapitreSuivant = (jeton: string, chapitre: number) =>
  action(jeton, "chapitre-suivant", undefined, { "X-Chapitre": String(chapitre) });
export const appeler = (jeton: string, suspect: string, chapitre: number, appels: number) =>
  action(jeton, "appels", suspect, { "X-Chapitre": String(chapitre), "X-Appels-Restants": String(appels) });
export const accuser = (jeton: string, suspect: string) => action(jeton, "accusations", suspect);
