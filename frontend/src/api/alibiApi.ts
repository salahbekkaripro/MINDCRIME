import { ProblemDetail } from "../types/enquete";
import { PartieAlibiDto, ScenarioAlibiDto } from "../types/alibi";

const API_BASE = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

async function lire<T>(response: Response): Promise<T> {
  if (!response.ok) {
    let message = `Erreur HTTP ${response.status}`;
    try {
      const problem = (await response.json()) as ProblemDetail;
      if (problem.title || problem.detail) {
        message = `${problem.title ?? "Erreur"} (${problem.status ?? response.status}) : ${problem.detail ?? ""}`;
      }
    } catch {
      message = `Erreur HTTP ${response.status}`;
    }
    throw new Error(message);
  }
  return (await response.json()) as T;
}

export async function chargerScenarioAlibi(): Promise<ScenarioAlibiDto> {
  return lire<ScenarioAlibiDto>(await fetch(`${API_BASE}/api/v1/alibi/scenario`));
}

export async function demarrerAlibi(): Promise<PartieAlibiDto> {
  return lire<PartieAlibiDto>(await fetch(`${API_BASE}/api/v1/alibi/parties`, { method: "POST" }));
}

export async function repondreAlibi(partieId: string, lieu: string): Promise<PartieAlibiDto> {
  const response = await fetch(`${API_BASE}/api/v1/alibi/parties/${encodeURIComponent(partieId)}/reponses`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ lieu })
  });
  return lire<PartieAlibiDto>(response);
}
