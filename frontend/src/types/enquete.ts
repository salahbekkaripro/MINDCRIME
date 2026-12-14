export type NiveauDifficulte = "FACILE" | "MOYEN" | "DIFFICILE";

export interface CreerPartieResponse {
  partieId: string;
}

export interface GenererEnqueteRequest {
  seed?: number;
  nombreSuspects: number;
  difficulte?: NiveauDifficulte;
  budgetIndicesMax?: number;
}

export interface CrimeDto {
  lieuId: string;
  lieuNom: string;
  creneauOrdre: number;
  creneauLibelle: string;
}

export interface SuspectDto {
  id: string;
  nom: string;
  profil: string;
}

export interface LieuDto {
  id: string;
  nom: string;
}

export interface IndiceVisibleDto {
  id: string;
  type: string;
  suspectId: string;
  lieuId: string;
  creneauLibelle: string;
  description: string;
}

export interface EnqueteVisibleDto {
  id: string;
  partieId: string;
  seed: number;
  crime: CrimeDto;
  suspects: SuspectDto[];
  lieux: LieuDto[];
  indicesVisibles: IndiceVisibleDto[];
  statutUnicite: string;
  difficulte: NiveauDifficulte;
  budgetIndicesMax: number;
  scoreDifficulte: number;
}

export interface AccuserSuspectRequest {
  suspectId: string;
}

export interface AccusationResponse {
  enqueteId: string;
  suspectAccuseId: string;
  suspectAccuseNom: string;
  correct: boolean;
  message: string;
}

export interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
}