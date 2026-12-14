export type NatureContrainte = 'PRESENCE' | 'ABSENCE' | 'PRESENCE_PARMI';
export type DeclarationContrainte = {
  id: string; partieId: string; auteurId: string; suspectConcerneId: string;
  instant: string; nature: NatureContrainte; lieuIds: string[];
};
export type InstantaneContraintes = {
  partieId: string; revision: string; perimetre: string; profilRegles: string;
  declarations: DeclarationContrainte[];
};
export type NoyauMinimal = {
  partieId: string; revision: string; perimetre: string; profilRegles: string;
  statut: 'NOYAU_TROUVE' | 'AUCUN_NOYAU' | 'NON_VERIFIABLE' | 'INTERROMPUE';
  minimalite: 'GARANTIE' | 'NON_APPLICABLE' | 'NON_GARANTIE';
  motif: 'CONTRAINTES_DE_PRESENCE_INCOMPATIBLES' | null; message: string;
  references: string[]; declarationsNoyau: DeclarationContrainte[];
  completude: 'COMPLETE' | 'INCOMPLETE'; nonExploitables: { id: string; raisons: string[] }[];
  nombreAppels: number; causeInterruption: 'LIMITE_APPELS' | 'BUDGET_VERIFICATION' | 'ANNULATION' | null;
};
