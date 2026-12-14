export type Role = "HOLMES" | "WATSON";
export type Statut = "EN_ATTENTE" | "EN_COURS" | "RESOLUE" | "ECHOUEE";

export interface Inscription {
  code: string;
  role: Role;
  jeton: string;
}

export interface Conclusion {
  suspect: string;
  nom: string;
  ecarte: boolean;
  verdict: string;
  motif: string;
}

export interface EtatCoop {
  code: string;
  role: Role;
  joueur: string;
  partenaire: string | null;
  statut: Statut;
  chapitre: number;
  chapitres: number;
  appelsRestants: number;
  affaire: { nom: string; description: string; sceneLieu: string; sceneLieuNom: string; sceneHeure: string };
  suspects: { code: string; nom: string }[];
  emploisDuTemps: {
    suspect: string;
    nom: string;
    etapes: { lieuNom: string; arriveeAuPlusTot: string; arriveeAuPlusTard: string; dureeSurPlaceMinutes: number }[];
  }[];
  temoignages: { temoin: string; nom: string; lieuNom: string; heure: string; nature: "PRESENCE" | "ABSENCE" }[];
  analyse: Conclusion[];
  appels: { de: Role; nom: string; verdict: string; motif: string; chapitre: number }[];
  maProposition: string | null;
  propositionPartenaire: string | null;
  resultat: string | null;
}
