import {
  AccusationDto,
  AffaireChronometreeDto,
  EtapeEmploiDuTempsDto,
  ReseauLieuxDto,
  VerificationDeplacementDto,
  VerificationEmploiDuTempsDto,
  VerifierDeplacementRequest
} from "./types";

const API_BASE = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

interface ProblemDetail {
  title?: string;
  status?: number;
  detail?: string;
}

async function lire<T>(reponse: Response): Promise<T> {
  if (!reponse.ok) {
    let message = `Erreur HTTP ${reponse.status}`;
    try {
      const probleme = (await reponse.json()) as ProblemDetail;
      if (probleme.title || probleme.detail) {
        message = `${probleme.title ?? "Erreur"} (${probleme.status ?? reponse.status}) : ${probleme.detail ?? ""}`;
      }
    } catch {
      // corps non JSON : on garde le message HTTP
    }
    throw new Error(message);
  }
  return (await reponse.json()) as T;
}

export async function creerPartie(): Promise<string> {
  const reponse = await fetch(`${API_BASE}/api/v1/parties`, { method: "POST" });
  return (await lire<{ partieId: string }>(reponse)).partieId;
}

export async function consulterReseau(reseauId: string): Promise<ReseauLieuxDto> {
  return lire(await fetch(`${API_BASE}/api/v1/reseaux/${encodeURIComponent(reseauId)}`));
}

export async function verifierDeplacement(
  partieId: string,
  requete: VerifierDeplacementRequest
): Promise<VerificationDeplacementDto> {
  const reponse = await fetch(
    `${API_BASE}/api/v1/parties/${encodeURIComponent(partieId)}/deplacements/verifications`,
    {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(requete)
    }
  );
  return lire(reponse);
}

export async function historique(partieId: string): Promise<VerificationDeplacementDto[]> {
  return lire(
    await fetch(`${API_BASE}/api/v1/parties/${encodeURIComponent(partieId)}/deplacements/verifications`)
  );
}

// ---------------------------------------------------------------- D3-B

export async function consulterAffaire(affaireId: string): Promise<AffaireChronometreeDto> {
  return lire(await fetch(`${API_BASE}/api/v1/affaires-chronometrees/${encodeURIComponent(affaireId)}`));
}

export async function verifierEmploiDuTemps(
  partieId: string,
  reseauId: string,
  suspect: string,
  etapes: EtapeEmploiDuTempsDto[]
): Promise<VerificationEmploiDuTempsDto> {
  const reponse = await fetch(
    `${API_BASE}/api/v1/parties/${encodeURIComponent(partieId)}/emplois-du-temps/verifications`,
    {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ reseauId, suspect, etapes })
    }
  );
  return lire(reponse);
}

export async function accuser(partieId: string, affaireId: string, suspectCode: string): Promise<AccusationDto> {
  const reponse = await fetch(
    `${API_BASE}/api/v1/parties/${encodeURIComponent(partieId)}/affaires-chronometrees/${encodeURIComponent(affaireId)}/accusations`,
    {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ suspectCode })
    }
  );
  return lire(reponse);
}
