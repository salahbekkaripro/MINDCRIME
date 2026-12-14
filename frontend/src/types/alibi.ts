/** D4-B (mode Alibi) : contrats de /api/v1/alibi. */
export interface MomentAlibiDto {
  instant: number;
  instantLibelle: string;
  lieuId: string;
}

export interface ScenarioAlibiDto {
  suspectNom: string;
  lieux: string[];
  lieuCrime: string;
  instantCrimeLibelle: string;
  nombreQuestions: number;
  emploiDuTemps: MomentAlibiDto[];
}

export type StatutAlibi = "EN_COURS" | "DEMASQUE" | "RELACHE";

export interface PartieAlibiDto {
  partieId: string;
  statut: StatutAlibi;
  questionsRestantes: number;
  questionInstant: number | null;
  questionLibelle: string | null;
  probabiliteDemasquerPourcent: number;
  reponses: MomentAlibiDto[];
  verdict: string | null;
}
