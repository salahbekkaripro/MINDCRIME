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

// ---------------------------------------------------------------- D3-B

export interface EtapeEmploiDuTempsDto {
  lieuId: string;
  arriveeAuPlusTot: string;
  arriveeAuPlusTard: string;
  dureeSurPlaceMinutes: number;
}

export interface SuspectAffaireDto {
  code: string;
  nom: string;
  etapes: EtapeEmploiDuTempsDto[];
}

export interface AffaireChronometreeDto {
  id: string;
  nom: string;
  description: string;
  reseauId: string;
  suspects: SuspectAffaireDto[];
}

export interface EtapeVerifieeDto {
  ordre: number;
  etape: EtapeEmploiDuTempsDto;
  lieuNom: string;
  statut: StatutDeplacement;
  trajet: { etapes: LieuDto[]; dureeMinutes: number } | null;
  arriveeProuvee: string | null;
  arriveeMinimale: string | null;
  attenteMinutes: number | null;
  motif: string;
}

export interface VerificationEmploiDuTempsDto {
  id: number;
  partieId: string;
  reseauId: string;
  suspect: string | null;
  statut: StatutDeplacement;
  etapeDecisive: number | null;
  etapesNonEvaluees: number;
  motif: string;
  etapes: EtapeVerifieeDto[];
}

export interface AccusationDto {
  id: number;
  affaireId: string;
  suspectCode: string;
  correct: boolean;
  message: string;
}
