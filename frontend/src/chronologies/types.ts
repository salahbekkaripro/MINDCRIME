export interface LieuDto {
  id: string;
  nom: string;
}

export interface LiaisonDto {
  lieuA: string;
  lieuB: string;
  /** null : liaison existante, durée inconnue */
  dureeMinutes: number | null;
}

export interface ReseauLieuxDto {
  id: string;
  nom: string;
  complet: boolean;
  lieux: LieuDto[];
  liaisons: LiaisonDto[];
}

export interface VerifierDeplacementRequest {
  reseauId: string;
  suspect?: string;
  lieuDepart: string;
  heureDepart: string;
  lieuArrivee: string;
  heureArrivee: string;
}

export type StatutDeplacement = "COMPATIBLE" | "INCOMPATIBLE" | "NON_VERIFIABLE";

export interface VerificationDeplacementDto {
  id: number;
  partieId: string;
  reseauId: string;
  suspect: string | null;
  lieuDepart: string;
  heureDepart: string;
  lieuArrivee: string;
  heureArrivee: string;
  statut: StatutDeplacement;
  tempsDisponibleMinutes: number;
  trajetMinimal: { etapes: LieuDto[]; dureeMinutes: number } | null;
  borneInferieureMinutes: number | null;
  motif: string;
}
