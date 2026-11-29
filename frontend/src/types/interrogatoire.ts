export interface InstantDto {
  minutes: number;
  libelle: string;
}

export interface SuspectVisibleDto {
  id: string;
  nom: string;
}

export interface PreuveVisibleDto {
  id: string;
  suspectId: string;
  description: string;
}

export interface ScenarioVisibleDto {
  lieuCrime: string;
  instantCrimeLibelle: string;
  lieux: { id: string; nom: string }[];
  instants: InstantDto[];
  suspects: SuspectVisibleDto[];
  preuves: PreuveVisibleDto[];
}

export interface QuestionRequest {
  suspectId: string;
  instant: number;
  preuvesRevelees: string[];
}

export interface DeclarationDto {
  suspectId: string;
  instant: number;
  instantLibelle: string;
  lieuId: string | null;
  texte: string;
}
