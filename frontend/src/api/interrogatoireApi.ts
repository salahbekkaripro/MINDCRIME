import { ProblemDetail } from "../types/enquete";
import { DeclarationDto, QuestionRequest, ScenarioVisibleDto } from "../types/interrogatoire";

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

export async function chargerScenario(): Promise<ScenarioVisibleDto> {
  return lire<ScenarioVisibleDto>(await fetch(`${API_BASE}/api/v1/interrogatoires/scenario`));
}

export async function poserQuestion(partieId: string, question: QuestionRequest): Promise<DeclarationDto> {
  const response = await fetch(`${API_BASE}/api/v1/parties/${encodeURIComponent(partieId)}/interrogatoires`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(question)
  });
  return lire<DeclarationDto>(response);
}

export async function listerDeclarations(partieId: string): Promise<DeclarationDto[]> {
  return lire<DeclarationDto[]>(
    await fetch(`${API_BASE}/api/v1/parties/${encodeURIComponent(partieId)}/interrogatoires`)
  );
}
